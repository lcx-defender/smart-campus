package com.lcx.campus.ai.infrastructure.persistence.repository;

import com.lcx.campus.ai.domain.enums.AiMemoryCleanupStatus;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiMemoryCleanupJobMapper;
import com.lcx.campus.ai.infrastructure.persistence.po.AiMemoryCleanupJobPo;
import com.lcx.campus.ai.port.MemoryCleanupPort;
import com.lcx.campus.ai.domain.model.MemoryCleanupJob;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class AiMemoryCleanupRepository implements MemoryCleanupPort {
    private final AiMemoryCleanupJobMapper mapper;
    public AiMemoryCleanupRepository(AiMemoryCleanupJobMapper mapper) { this.mapper = mapper; }

    @Override
    public void enqueue(Long tenantId, Long userId, Long conversationId) {
        AiMemoryCleanupJobPo po = new AiMemoryCleanupJobPo();
        po.setTenantId(tenantId); po.setUserId(userId); po.setConversationId(conversationId);
        po.setStatus(AiMemoryCleanupStatus.PENDING.getCode()); po.setAttemptCount(0);
        po.setNextRunAt(LocalDateTime.now()); po.setCreateTime(LocalDateTime.now()); po.setUpdateTime(po.getCreateTime());
        mapper.insert(po);
    }

    @Override
    public Optional<MemoryCleanupJob> claimDue() {
        AiMemoryCleanupJobPo candidate = mapper.selectOne(new QueryWrapper<AiMemoryCleanupJobPo>()
                .eq("status", AiMemoryCleanupStatus.PENDING.getCode()).le("next_run_at", LocalDateTime.now())
                .orderByAsc("memory_cleanup_job_id").last("LIMIT 1"));
        if (candidate == null) return Optional.empty();
        AiMemoryCleanupJobPo changes = new AiMemoryCleanupJobPo();
        changes.setStatus(AiMemoryCleanupStatus.RUNNING.getCode()); changes.setUpdateTime(LocalDateTime.now());
        int claimed = mapper.update(changes, new UpdateWrapper<AiMemoryCleanupJobPo>()
                .eq("memory_cleanup_job_id", candidate.getMemoryCleanupJobId())
                .eq("status", AiMemoryCleanupStatus.PENDING.getCode()));
        return claimed == 1 ? Optional.of(new MemoryCleanupJob(candidate.getMemoryCleanupJobId(),
                candidate.getTenantId(), candidate.getUserId(), candidate.getConversationId(),
                candidate.getAttemptCount())) : Optional.empty();
    }

    @Override
    public void complete(Long jobId) {
        update(jobId, AiMemoryCleanupStatus.COMPLETED.getCode(), null, null, null);
    }

    @Override
    public void retry(Long jobId, Integer attemptCount, String errorMessage) {
        int nextAttempt = attemptCount + 1;
        update(jobId, nextAttempt >= 10 ? AiMemoryCleanupStatus.FAILED.getCode()
                        : AiMemoryCleanupStatus.PENDING.getCode(), nextAttempt,
                LocalDateTime.now().plusSeconds(Math.min(300, 1L << Math.min(nextAttempt, 8))),
                errorMessage == null ? "Redis 清理失败" : errorMessage.substring(0, Math.min(500, errorMessage.length())));
    }

    private void update(Long jobId, Integer status, Integer attempts, LocalDateTime nextRunAt, String error) {
        AiMemoryCleanupJobPo changes = new AiMemoryCleanupJobPo();
        changes.setStatus(status); changes.setAttemptCount(attempts); changes.setNextRunAt(nextRunAt);
        changes.setLastError(error); changes.setUpdateTime(LocalDateTime.now());
        mapper.update(changes, new UpdateWrapper<AiMemoryCleanupJobPo>().eq("memory_cleanup_job_id", jobId));
    }
}
