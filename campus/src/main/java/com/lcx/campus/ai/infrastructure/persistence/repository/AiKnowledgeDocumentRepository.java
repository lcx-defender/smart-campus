package com.lcx.campus.ai.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.ai.domain.enums.KnowledgeDocumentStatus;
import com.lcx.campus.ai.domain.enums.KnowledgeIngestionStage;
import com.lcx.campus.ai.domain.enums.KnowledgeJobStatus;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentReservation;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentDeletion;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentDetails;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentObject;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentPage;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentStoredVersion;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentUploadResult;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentVersionDetails;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiIngestionJobMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeDocumentMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeDocumentVersionMapper;
import com.lcx.campus.ai.infrastructure.persistence.po.AiIngestionJobPo;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeBasePo;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeDocumentPo;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeDocumentVersionPo;
import com.lcx.campus.ai.port.KnowledgeDocumentStorePort;
import com.lcx.campus.exception.common.DataNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class AiKnowledgeDocumentRepository implements KnowledgeDocumentStorePort {

    private final AiKnowledgeBaseMapper knowledgeBaseMapper;
    private final AiKnowledgeDocumentMapper documentMapper;
    private final AiKnowledgeDocumentVersionMapper versionMapper;
    private final AiIngestionJobMapper jobMapper;

    public AiKnowledgeDocumentRepository(AiKnowledgeBaseMapper knowledgeBaseMapper,
                                         AiKnowledgeDocumentMapper documentMapper,
                                         AiKnowledgeDocumentVersionMapper versionMapper,
                                         AiIngestionJobMapper jobMapper) {
        this.knowledgeBaseMapper = knowledgeBaseMapper;
        this.documentMapper = documentMapper;
        this.versionMapper = versionMapper;
        this.jobMapper = jobMapper;
    }

    @Override
    public boolean knowledgeBaseExists(Long tenantId, Long knowledgeBaseId) {
        return knowledgeBaseMapper.selectCount(new QueryWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", tenantId).eq("knowledge_base_id", knowledgeBaseId)) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeDocumentReservation reserve(Long tenantId, Long knowledgeBaseId, Long documentId,
                                                String documentName, Long userId) {
        boolean newDocument = documentId == null;
        AiKnowledgeDocumentPo document;
        if (newDocument) {
            document = new AiKnowledgeDocumentPo();
            document.setTenantId(tenantId);
            document.setKnowledgeBaseId(knowledgeBaseId);
            document.setName(documentName);
            document.setStatus(KnowledgeDocumentStatus.UPLOADED.getCode());
            document.setCreateBy(userId);
            document.setUpdateBy(userId);
            documentMapper.insert(document);
        } else {
            document = requireDocument(tenantId, knowledgeBaseId, documentId);
        }
        Integer maxVersion = versionMapper.selectObjs(new QueryWrapper<AiKnowledgeDocumentVersionPo>()
                        .select("MAX(version_no)").eq("tenant_id", tenantId)
                        .eq("document_id", document.getDocumentId())).stream()
                .findFirst().map(value -> ((Number) value).intValue()).orElse(0);
        int versionNo = maxVersion + 1;
        AiKnowledgeDocumentVersionPo version = new AiKnowledgeDocumentVersionPo();
        version.setTenantId(tenantId);
        version.setKnowledgeBaseId(knowledgeBaseId);
        version.setDocumentId(document.getDocumentId());
        version.setVersionNo(versionNo);
        version.setStatus(KnowledgeDocumentStatus.UPLOADED.getCode());
        version.setStage(KnowledgeIngestionStage.NONE.getCode());
        version.setObjectKey("__reserved__/" + document.getDocumentId() + "/" + versionNo);
        version.setOriginalFileName(documentName);
        version.setContentType("application/octet-stream");
        version.setFileSize(0L);
        version.setContentHash("0".repeat(64));
        version.setChunkCount(0);
        version.setCreateBy(userId);
        versionMapper.insert(version);
        return new KnowledgeDocumentReservation(document.getDocumentId(), version.getDocumentVersionId(),
                versionNo, newDocument);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeDocumentUploadResult completeUpload(KnowledgeDocumentStoredVersion value) {
        AiKnowledgeDocumentVersionPo changes = new AiKnowledgeDocumentVersionPo();
        changes.setObjectKey(value.objectKey());
        changes.setOriginalFileName(value.originalFileName());
        changes.setContentType(value.contentType());
        changes.setFileSize(value.fileSize());
        changes.setContentHash(value.contentHash());
        changes.setStatus(KnowledgeDocumentStatus.UPLOADED.getCode());
        changes.setStage(KnowledgeIngestionStage.NONE.getCode());
        int updated = versionMapper.update(changes, new UpdateWrapper<AiKnowledgeDocumentVersionPo>()
                .eq("tenant_id", value.tenantId())
                .eq("document_version_id", value.documentVersionId())
                .likeRight("object_key", "__reserved__/"));
        if (updated != 1) {
            throw new IllegalStateException("文档版本预留记录失效");
        }
        AiIngestionJobPo job = new AiIngestionJobPo();
        job.setTenantId(value.tenantId());
        job.setKnowledgeBaseId(value.knowledgeBaseId());
        job.setDocumentId(value.documentId());
        job.setDocumentVersionId(value.documentVersionId());
        job.setVersionNo(value.versionNo());
        job.setContentHash(value.contentHash());
        job.setJobGeneration(1);
        job.setStatus(KnowledgeJobStatus.PENDING.getCode());
        job.setStage(KnowledgeIngestionStage.NONE.getCode());
        job.setAttemptCount(0);
        job.setNextRunAt(LocalDateTime.now());
        jobMapper.insert(job);
        return new KnowledgeDocumentUploadResult(value.documentId(), value.documentVersionId(), value.versionNo(),
                KnowledgeDocumentStatus.UPLOADED.getCode(), KnowledgeIngestionStage.NONE.getCode(),
                KnowledgeJobStatus.PENDING.getCode(), value.objectKey());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long tenantId, KnowledgeDocumentReservation reservation) {
        versionMapper.delete(new QueryWrapper<AiKnowledgeDocumentVersionPo>()
                .eq("tenant_id", tenantId).eq("document_version_id", reservation.documentVersionId())
                .likeRight("object_key", "__reserved__/"));
        if (reservation.newDocument()) {
            documentMapper.delete(new QueryWrapper<AiKnowledgeDocumentPo>()
                    .eq("tenant_id", tenantId).eq("document_id", reservation.documentId())
                    .isNull("active_version_no"));
        }
    }

    private AiKnowledgeDocumentPo requireDocument(Long tenantId, Long knowledgeBaseId, Long documentId) {
        AiKnowledgeDocumentPo result = documentMapper.selectOne(new QueryWrapper<AiKnowledgeDocumentPo>()
                .eq("tenant_id", tenantId).eq("knowledge_base_id", knowledgeBaseId)
                .eq("document_id", documentId));
        if (result == null) {
            throw new DataNotFoundException("知识文档不存在");
        }
        return result;
    }

    @Override
    public KnowledgeDocumentPage page(Long tenantId, Long knowledgeBaseId, String name, Integer status,
                                      int pageNo, int pageSize) {
        Page<AiKnowledgeDocumentPo> result = documentMapper.selectPage(Page.of(pageNo, pageSize),
                new QueryWrapper<AiKnowledgeDocumentPo>().eq("tenant_id", tenantId)
                        .eq("knowledge_base_id", knowledgeBaseId)
                        .like(name != null && !name.isBlank(), "name", name)
                        .eq(status != null, "status", status)
                        .ne("status", KnowledgeDocumentStatus.DELETING.getCode())
                        .orderByDesc("update_time").orderByDesc("document_id"));
        return new KnowledgeDocumentPage(result.getTotal(), result.getPages(), result.getRecords().stream()
                .map(document -> toDetails(document, List.of())).toList());
    }

    @Override
    public KnowledgeDocumentDetails details(Long tenantId, Long knowledgeBaseId, Long documentId) {
        AiKnowledgeDocumentPo document = requireDocument(tenantId, knowledgeBaseId, documentId);
        List<KnowledgeDocumentVersionDetails> versions = versionMapper.selectList(
                        versionQuery(tenantId, knowledgeBaseId, documentId).orderByDesc("version_no")).stream()
                .map(this::toVersionDetails).toList();
        return toDetails(document, versions);
    }

    @Override
    public void changeStatus(Long tenantId, Long knowledgeBaseId, Long documentId, Integer status, Long userId) {
        requireDocument(tenantId, knowledgeBaseId, documentId);
        AiKnowledgeDocumentPo changes = new AiKnowledgeDocumentPo();
        changes.setStatus(status);
        changes.setUpdateBy(userId);
        documentMapper.update(changes, documentUpdate(tenantId, knowledgeBaseId, documentId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retry(Long tenantId, Long knowledgeBaseId, Long documentId, Long userId) {
        AiKnowledgeDocumentPo document = requireDocument(tenantId, knowledgeBaseId, documentId);
        AiKnowledgeDocumentVersionPo version = versionMapper.selectOne(versionQuery(tenantId, knowledgeBaseId,
                documentId).in("status", KnowledgeDocumentStatus.FAILED.getCode(),
                KnowledgeDocumentStatus.OCR_REQUIRED.getCode()).orderByDesc("version_no").last("LIMIT 1"));
        if (version == null) {
            throw new IllegalArgumentException("没有可重试的失败版本");
        }
        AiIngestionJobPo job = new AiIngestionJobPo();
        job.setTenantId(tenantId);
        job.setKnowledgeBaseId(knowledgeBaseId);
        job.setDocumentId(documentId);
        job.setDocumentVersionId(version.getDocumentVersionId());
        job.setVersionNo(version.getVersionNo());
        job.setContentHash(version.getContentHash());
        Integer generation = jobMapper.selectObjs(new QueryWrapper<AiIngestionJobPo>()
                        .select("MAX(job_generation)").eq("tenant_id", tenantId)
                        .eq("document_id", documentId).eq("version_no", version.getVersionNo())
                        .eq("content_hash", version.getContentHash())).stream().findFirst()
                .map(value -> ((Number) value).intValue()).orElse(0) + 1;
        job.setJobGeneration(generation);
        job.setStatus(KnowledgeJobStatus.PENDING.getCode());
        job.setStage(KnowledgeIngestionStage.NONE.getCode());
        job.setAttemptCount(0);
        job.setNextRunAt(LocalDateTime.now());
        jobMapper.insert(job);
        AiKnowledgeDocumentVersionPo changes = new AiKnowledgeDocumentVersionPo();
        changes.setStatus(KnowledgeDocumentStatus.QUEUED.getCode());
        changes.setStage(KnowledgeIngestionStage.NONE.getCode());
        changes.setErrorCode(null);
        changes.setErrorMessage(null);
        versionMapper.update(changes, new UpdateWrapper<AiKnowledgeDocumentVersionPo>()
                .eq("tenant_id", tenantId).eq("document_version_id", version.getDocumentVersionId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeDocumentDeletion markDeleting(Long tenantId, Long knowledgeBaseId, Long documentId, Long userId) {
        requireDocument(tenantId, knowledgeBaseId, documentId);
        AiKnowledgeDocumentPo changes = new AiKnowledgeDocumentPo();
        changes.setStatus(KnowledgeDocumentStatus.DELETING.getCode());
        changes.setUpdateBy(userId);
        documentMapper.update(changes, documentUpdate(tenantId, knowledgeBaseId, documentId));
        List<KnowledgeDocumentObject> objects = versionMapper.selectList(
                        versionQuery(tenantId, knowledgeBaseId, documentId)).stream()
                .map(version -> new KnowledgeDocumentObject(version.getVersionNo(), version.getObjectKey(),
                        version.getIndexNamespace())).toList();
        return new KnowledgeDocumentDeletion(tenantId, knowledgeBaseId, documentId, objects);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFacts(Long tenantId, Long knowledgeBaseId, Long documentId) {
        AiKnowledgeDocumentPo document = requireDocument(tenantId, knowledgeBaseId, documentId);
        if (!KnowledgeDocumentStatus.DELETING.getCode().equals(document.getStatus())) {
            throw new IllegalStateException("文档未进入删除中状态");
        }
        jobMapper.delete(new QueryWrapper<AiIngestionJobPo>().eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId).eq("document_id", documentId));
        versionMapper.delete(versionQuery(tenantId, knowledgeBaseId, documentId));
        documentMapper.delete(documentUpdate(tenantId, knowledgeBaseId, documentId));
    }

    private QueryWrapper<AiKnowledgeDocumentVersionPo> versionQuery(Long tenantId, Long knowledgeBaseId,
                                                                     Long documentId) {
        return new QueryWrapper<AiKnowledgeDocumentVersionPo>().eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId).eq("document_id", documentId);
    }

    private UpdateWrapper<AiKnowledgeDocumentPo> documentUpdate(Long tenantId, Long knowledgeBaseId,
                                                                 Long documentId) {
        return new UpdateWrapper<AiKnowledgeDocumentPo>().eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId).eq("document_id", documentId);
    }

    private KnowledgeDocumentDetails toDetails(AiKnowledgeDocumentPo document,
                                               List<KnowledgeDocumentVersionDetails> versions) {
        return new KnowledgeDocumentDetails(document.getDocumentId(), document.getKnowledgeBaseId(),
                document.getName(), document.getStatus(), document.getActiveVersionNo(), versions);
    }

    private KnowledgeDocumentVersionDetails toVersionDetails(AiKnowledgeDocumentVersionPo version) {
        return new KnowledgeDocumentVersionDetails(version.getDocumentVersionId(), version.getVersionNo(),
                version.getStatus(), version.getStage(), version.getOriginalFileName(), version.getContentType(),
                version.getFileSize(), version.getChunkCount(), version.getErrorCode(), version.getErrorMessage());
    }
}
