package com.lcx.campus.ai.port;

import java.io.InputStream;

public interface KnowledgeFileStoragePort {

    String store(String objectKey, InputStream inputStream, long size, String contentType);

    InputStream read(String objectKey);

    void delete(String objectKey);
}
