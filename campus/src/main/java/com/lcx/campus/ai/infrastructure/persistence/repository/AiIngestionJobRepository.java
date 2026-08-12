package com.lcx.campus.ai.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcx.campus.ai.domain.enums.KnowledgeDocumentStatus;
import com.lcx.campus.ai.domain.enums.KnowledgeJobStatus;
import com.lcx.campus.ai.domain.model.IngestionFailureDecision;
import com.lcx.campus.ai.domain.model.IngestionJob;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiIngestionJobMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeDocumentMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeDocumentVersionMapper;
import com.lcx.campus.ai.infrastructure.persistence.po.AiIngestionJobPo;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeDocumentPo;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeDocumentVersionPo;
import com.lcx.campus.ai.port.IngestionJobStorePort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Repository
public class AiIngestionJobRepository implements IngestionJobStorePort {
    private static final int CANDIDATE_LIMIT = 20;

    private final AiIngestionJobMapper jobMapper;
    private final AiKnowledgeDocumentMapper documentMapper;
    private final AiKnowledgeDocumentVersionMapper versionMapper;

    public AiIngestionJobRepository(AiIngestionJobMapper jobMapper,
                                    AiKnowledgeDocumentMapper documentMapper,
                                    AiKnowledgeDocumentVersionMapper versionMapper) {
        this.jobMapper = jobMapper;
        this.documentMapper = documentMapper;
        this.versionMapper = versionMapper;
    }

    @Override
    public Optional<IngestionJob> claim(String owner, Instant now, Duration leaseDuration) {
        LocalDateTime current = LocalDateTime.ofInstant(now, ZoneOffset.UTC);
        List<AiIngestionJobPo> candidates = jobMapper.selectList(new QueryWrapper<AiIngestionJobPo>()
                .and(wrapper -> wrapper.eq("status", KnowledgeJobStatus.PENDING.getCode())
                        .le("next_run_at", current)
                        .or(expired -> expired.eq("status", KnowledgeJobStatus.RUNNING.getCode())
                                .lt("lease_until", current)))
                .orderByAsc("next_run_at").orderByAsc("ingestion_job_id")
                .last("LIMIT " + CANDIDATE_LIMIT));
        for (AiIngestionJobPo candidate : candidates) {
            UpdateWrapper<AiIngestionJobPo> claim = new UpdateWrapper<AiIngestionJobPo>()
                    .eq("ingestion_job_id", candidate.getIngestionJobId())
                    .and(wrapper -> wrapper.eq("status", KnowledgeJobStatus.PENDING.getCode())
                            .le("next_run_at", current)
                            .or(expired -> expired.eq("status", KnowledgeJobStatus.RUNNING.getCode())
                                    .lt("lease_until", current)))
                    .set("status", KnowledgeJobStatus.RUNNING.getCode())
                    .set("lease_owner", owner)
                    .set("lease_until", current.plus(leaseDuration))
                    .setSql("attempt_count = attempt_count + 1");
            if (jobMapper.update(null, claim) == 1) {
                AiIngestionJobPo claimed = jobMapper.selectById(candidate.getIngestionJobId());
                return Optional.of(toDomain(claimed));
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean renew(Long jobId, String owner, Instant now, Duration leaseDuration) {
        LocalDateTime current = LocalDateTime.ofInstant(now, ZoneOffset.UTC);
        return jobMapper.update(null, new UpdateWrapper<AiIngestionJobPo>()
                .eq("ingestion_job_id", jobId).eq("status", KnowledgeJobStatus.RUNNING.getCode())
                .eq("lease_owner", owner).ge("lease_until", current)
                .set("lease_until", current.plus(leaseDuration))) == 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void succeed(Long jobId, String owner) {
        AiIngestionJobPo job = requireOwned(jobId, owner);
        int updated = jobMapper.update(null, ownedUpdate(jobId, owner)
                .set("status", KnowledgeJobStatus.SUCCEEDED.getCode())
                .set("lease_owner", null).set("lease_until", null)
                .set("error_code", null).set("error_message", null));
        if (updated != 1) {
            throw new IllegalStateException("摄取任务租约已丢失");
        }
        versionMapper.update(null, new UpdateWrapper<AiKnowledgeDocumentVersionPo>()
                .eq("tenant_id", job.getTenantId()).eq("document_version_id", job.getDocumentVersionId())
                .set("status", KnowledgeDocumentStatus.READY.getCode()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fail(Long jobId, String owner, IngestionFailureDecision decision,
                     String errorCode, String safeErrorMessage, boolean ocrRequired) {
        AiIngestionJobPo job = requireOwned(jobId, owner);
        int updated = jobMapper.update(null, ownedUpdate(jobId, owner)
                .set("status", decision.status()).set("next_run_at", utc(decision.nextRunAt()))
                .set("lease_owner", null).set("lease_until", null)
                .set("error_code", errorCode).set("error_message", safeErrorMessage));
        if (updated != 1) {
            throw new IllegalStateException("摄取任务租约已丢失");
        }
        Integer documentStatus = ocrRequired ? KnowledgeDocumentStatus.OCR_REQUIRED.getCode()
                : (decision.retryable() ? KnowledgeDocumentStatus.QUEUED.getCode()
                : KnowledgeDocumentStatus.FAILED.getCode());
        versionMapper.update(null, new UpdateWrapper<AiKnowledgeDocumentVersionPo>()
                .eq("tenant_id", job.getTenantId()).eq("document_version_id", job.getDocumentVersionId())
                .set("status", documentStatus).set("error_code", errorCode)
                .set("error_message", safeErrorMessage));
        documentMapper.update(null, new UpdateWrapper<AiKnowledgeDocumentPo>()
                .eq("tenant_id", job.getTenantId()).eq("document_id", job.getDocumentId())
                .ne("status", KnowledgeDocumentStatus.DISABLED.getCode())
                .ne("status", KnowledgeDocumentStatus.DELETING.getCode())
                .set("status", documentStatus));
    }

    private AiIngestionJobPo requireOwned(Long jobId, String owner) {
        AiIngestionJobPo job = jobMapper.selectOne(new QueryWrapper<AiIngestionJobPo>()
                .eq("ingestion_job_id", jobId).eq("status", KnowledgeJobStatus.RUNNING.getCode())
                .eq("lease_owner", owner));
        if (job == null) {
            throw new IllegalStateException("摄取任务租约已丢失");
        }
        return job;
    }

    private UpdateWrapper<AiIngestionJobPo> ownedUpdate(Long jobId, String owner) {
        return new UpdateWrapper<AiIngestionJobPo>().eq("ingestion_job_id", jobId)
                .eq("status", KnowledgeJobStatus.RUNNING.getCode()).eq("lease_owner", owner);
    }

    private IngestionJob toDomain(AiIngestionJobPo po) {
        return new IngestionJob(po.getIngestionJobId(), po.getTenantId(), po.getKnowledgeBaseId(),
                po.getDocumentId(), po.getDocumentVersionId(), po.getVersionNo(), po.getContentHash(),
                po.getJobGeneration(), po.getAttemptCount());
    }

    private LocalDateTime utc(Instant value) {
        return LocalDateTime.ofInstant(value, ZoneOffset.UTC);
    }
}
