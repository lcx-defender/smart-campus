package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.enums.KnowledgeDocumentStatus;
import com.lcx.campus.ai.domain.enums.KnowledgeIngestionStage;
import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentReservation;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentDeletion;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentDetails;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentPage;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentStoredVersion;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentUpload;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentUploadResult;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.KnowledgeDocumentStorePort;
import com.lcx.campus.ai.port.KnowledgeFileStoragePort;
import com.lcx.campus.ai.port.KnowledgeIndexPort;
import com.lcx.campus.exception.common.DataNotFoundException;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class KnowledgeDocumentApplicationService {
    public static final long MAX_FILE_SIZE = 50L * 1024 * 1024;

    private static final Map<String, Set<String>> MIME_BY_EXTENSION = Map.of(
            "pdf", Set.of("application/pdf"),
            "docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            "txt", Set.of("text/plain"),
            "md", Set.of("text/markdown", "text/plain")
    );

    private final KnowledgeDocumentStorePort store;
    private final KnowledgeFileStoragePort storage;
    private final CurrentAiUserPort currentUser;
    private final Optional<KnowledgeIndexPort> index;

    public KnowledgeDocumentApplicationService(KnowledgeDocumentStorePort store,
                                               KnowledgeFileStoragePort storage,
                                               CurrentAiUserPort currentUser,
                                               Optional<KnowledgeIndexPort> index) {
        this.store = store;
        this.storage = storage;
        this.currentUser = currentUser;
        this.index = index;
    }

    public KnowledgeDocumentPage page(Long knowledgeBaseId, String name, Integer status,
                                      Integer pageNo, Integer pageSize) {
        AiUserContext user = currentUser.get();
        if (status != null) {
            KnowledgeDocumentStatus.fromCode(status);
        }
        return store.page(user.tenantId(), knowledgeBaseId, name, status,
                pageNo == null || pageNo < 1 ? 1 : pageNo,
                pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100));
    }

    public KnowledgeDocumentDetails details(Long knowledgeBaseId, Long documentId) {
        AiUserContext user = currentUser.get();
        return store.details(user.tenantId(), knowledgeBaseId, documentId);
    }

    public void changeStatus(Long knowledgeBaseId, Long documentId, Integer status) {
        AiUserContext user = currentUser.get();
        KnowledgeDocumentStatus target = KnowledgeDocumentStatus.fromCode(status);
        if (target != KnowledgeDocumentStatus.ACTIVE && target != KnowledgeDocumentStatus.DISABLED) {
            throw new IllegalArgumentException("文档管理接口仅允许启用或停用");
        }
        store.changeStatus(user.tenantId(), knowledgeBaseId, documentId, target.getCode(), user.userId());
    }

    public void retry(Long knowledgeBaseId, Long documentId) {
        AiUserContext user = currentUser.get();
        store.retry(user.tenantId(), knowledgeBaseId, documentId, user.userId());
    }

    public void delete(Long knowledgeBaseId, Long documentId) {
        AiUserContext user = currentUser.get();
        KnowledgeDocumentDeletion deletion = store.markDeleting(user.tenantId(), knowledgeBaseId,
                documentId, user.userId());
        deletion.objects().forEach(object -> {
            if (object.indexNamespace() != null && !object.indexNamespace().isBlank()) {
                index.ifPresent(value -> value.deleteNamespace(new IndexNamespace(deletion.tenantId(),
                        deletion.knowledgeBaseId(), deletion.documentId(), object.versionNo())));
            }
            storage.delete(object.objectKey());
        });
        store.deleteFacts(user.tenantId(), knowledgeBaseId, documentId);
    }

    public KnowledgeDocumentUploadResult upload(Long knowledgeBaseId, Long documentId,
                                                KnowledgeDocumentUpload upload) {
        AiUserContext user = currentUser.get();
        if (!store.knowledgeBaseExists(user.tenantId(), knowledgeBaseId)) {
            throw new DataNotFoundException("知识库不存在");
        }
        validate(upload.originalFileName(), upload.contentType(), upload.content().length);
        validateMagic(extension(upload.originalFileName()), upload.content());
        KnowledgeDocumentReservation reservation = store.reserve(user.tenantId(), knowledgeBaseId,
                documentId, upload.originalFileName(), user.userId());
        String objectKey = objectKey(user.tenantId(), knowledgeBaseId, reservation, upload.originalFileName());
        boolean objectStored = false;
        try {
            storage.store(objectKey, new ByteArrayInputStream(upload.content()),
                    upload.content().length, upload.contentType());
            objectStored = true;
            return store.completeUpload(new KnowledgeDocumentStoredVersion(user.tenantId(), knowledgeBaseId,
                    reservation.documentId(), reservation.documentVersionId(), reservation.versionNo(), objectKey,
                    upload.originalFileName(), upload.contentType(), (long) upload.content().length,
                    sha256(upload.content()), user.userId()));
        } catch (RuntimeException exception) {
            if (objectStored) {
                storage.delete(objectKey);
            }
            store.cancelReservation(user.tenantId(), reservation);
            throw exception;
        }
    }

    public void validate(String fileName, String contentType, long size) {
        if (fileName == null || fileName.isBlank() || fileName.length() > 255) {
            throw new IllegalArgumentException("文件名无效");
        }
        if (size <= 0 || size > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小必须在 1 字节到 50MB 之间");
        }
        String extension = extension(fileName);
        Set<String> mimeTypes = MIME_BY_EXTENSION.get(extension);
        if (mimeTypes == null || contentType == null || !mimeTypes.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("文件扩展名与 MIME 类型不匹配");
        }
    }

    private void validateMagic(String extension, byte[] content) {
        if ("pdf".equals(extension) && !startsWith(content, "%PDF".getBytes())) {
            throw new IllegalArgumentException("PDF 文件签名无效");
        }
        if ("docx".equals(extension) && !startsWith(content, new byte[]{'P', 'K'})) {
            throw new IllegalArgumentException("DOCX 文件签名无效");
        }
    }

    private boolean startsWith(byte[] content, byte[] prefix) {
        if (content.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (content[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private String objectKey(Long tenantId, Long knowledgeBaseId, KnowledgeDocumentReservation reservation,
                             String originalFileName) {
        String safeName = originalFileName.replace('\\', '/');
        safeName = safeName.substring(safeName.lastIndexOf('/') + 1).replaceAll("[^a-zA-Z0-9._-]", "_");
        return "knowledge/%d/%d/%d/%d/%s".formatted(tenantId, knowledgeBaseId,
                reservation.documentId(), reservation.versionNo(), safeName);
    }

    private String extension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("JVM 不支持 SHA-256", exception);
        }
    }
}
