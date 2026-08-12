package com.lcx.campus.ai.infrastructure.storage;

import com.lcx.campus.ai.port.KnowledgeFileStoragePort;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Component
public class ExistingStorageKnowledgeFileAdapter implements KnowledgeFileStoragePort {

    private final FileStorageService storageService;

    public ExistingStorageKnowledgeFileAdapter(FileStorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public String store(String objectKey, InputStream inputStream, long size, String contentType) {
        KeyParts parts = split(objectKey);
        FileInfo uploaded = storageService.of(inputStream, parts.fileName(), contentType, size)
                .setPath(parts.path())
                .setSaveFilename(parts.fileName())
                .upload();
        if (uploaded == null) {
            throw new IllegalStateException("知识文档对象上传失败");
        }
        return objectKey;
    }

    @Override
    public InputStream read(String objectKey) {
        return new ByteArrayInputStream(storageService.download(fileInfo(objectKey)).bytes());
    }

    @Override
    public void delete(String objectKey) {
        FileInfo fileInfo = fileInfo(objectKey);
        if (storageService.exists(fileInfo) && !storageService.delete(fileInfo)) {
            throw new IllegalStateException("知识文档对象删除失败");
        }
    }

    private FileInfo fileInfo(String objectKey) {
        KeyParts parts = split(objectKey);
        return new FileInfo("", parts.path(), parts.fileName()).setPlatform(storageService.getDefaultPlatform());
    }

    private KeyParts split(String objectKey) {
        int slash = objectKey.lastIndexOf('/');
        if (slash <= 0 || slash == objectKey.length() - 1 || objectKey.contains("..")) {
            throw new IllegalArgumentException("非法对象 Key");
        }
        return new KeyParts(objectKey.substring(0, slash + 1), objectKey.substring(slash + 1));
    }

    private record KeyParts(String path, String fileName) {
    }
}
