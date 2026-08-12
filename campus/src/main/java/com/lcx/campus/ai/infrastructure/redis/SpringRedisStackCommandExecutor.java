package com.lcx.campus.ai.infrastructure.redis;

import com.lcx.campus.ai.domain.model.AuthorizedSearchRequest;
import com.lcx.campus.ai.domain.model.IndexChunk;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import com.lcx.campus.ai.domain.model.RetrievalCandidate;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class SpringRedisStackCommandExecutor implements RedisStackCommandExecutor {
    private final StringRedisTemplate redis;

    public SpringRedisStackCommandExecutor(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void createIndex(String indexName, String keyPrefix, int dimension) {
        try {
            execute("FT.CREATE", indexName, "ON", "HASH", "PREFIX", "1", keyPrefix, "SCHEMA",
                    "tenant", "TAG", "kb", "TAG", "document", "TAG", "version", "NUMERIC",
                    "status", "NUMERIC", "roles", "TAG", "SEPARATOR", "|", "departments", "TAG",
                    "SEPARATOR", "|", "content", "TEXT", "page", "NUMERIC", "section", "TEXT",
                    "vector", "VECTOR", "HNSW", "6", "TYPE", "FLOAT32", "DIM", String.valueOf(dimension),
                    "DISTANCE_METRIC", "COSINE");
        } catch (RuntimeException exception) {
            if (!String.valueOf(exception.getMessage()).contains("Index already exists")) {
                throw exception;
            }
        }
    }

    @Override
    public void put(String key, IndexNamespace namespace, IndexChunk chunk) {
        java.util.Map<byte[], byte[]> values = new java.util.HashMap<>();
        values.put(bytes("tenant"), bytes(namespace.tenantId().toString()));
        values.put(bytes("kb"), bytes(namespace.knowledgeBaseId().toString()));
        values.put(bytes("document"), bytes(namespace.documentId().toString()));
        values.put(bytes("version"), bytes(namespace.versionNo().toString()));
        values.put(bytes("status"), bytes("4"));
        values.put(bytes("roles"), bytes(join(chunk.roleIds())));
        values.put(bytes("departments"), bytes(join(chunk.deptIds())));
        values.put(bytes("content"), bytes(chunk.content()));
        values.put(bytes("page"), bytes(chunk.pageNumber() == null ? "0" : chunk.pageNumber().toString()));
        values.put(bytes("section"), bytes(chunk.sectionPath() == null ? "" : chunk.sectionPath()));
        values.put(bytes("vector"), vectorBytes(chunk.vector().values()));
        redis.execute((RedisCallback<Object>) connection -> {
            connection.hashCommands().hMSet(bytes(key), values);
            return null;
        });
    }

    @Override
    public long count(String indexName) {
        Object result = execute("FT.SEARCH", indexName, "*", "LIMIT", "0", "0");
        if (result instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Number number) {
            return number.longValue();
        }
        return 0;
    }

    @Override
    public void activate(IndexNamespace namespace, String indexName) {
        redis.opsForValue().set(activeKey(namespace), indexName);
        redis.opsForSet().add("ai:active:tenant:" + namespace.tenantId(), activeKey(namespace));
    }

    @Override
    public List<RetrievalCandidate> search(AuthorizedSearchRequest request) {
        throw new UnsupportedOperationException("授权混合检索由 Task 9 接入");
    }

    @Override
    public void delete(String indexName) {
        try {
            execute("FT.DROPINDEX", indexName, "DD");
        } catch (RuntimeException exception) {
            if (!String.valueOf(exception.getMessage()).contains("Unknown Index name")) {
                throw exception;
            }
        }
    }

    private Object execute(String command, String... arguments) {
        return redis.execute((RedisCallback<Object>) connection -> connection.execute(command,
                java.util.Arrays.stream(arguments).map(this::bytes).toArray(byte[][]::new)));
    }

    private String activeKey(IndexNamespace namespace) {
        return "ai:active:%d:%d:%d".formatted(namespace.tenantId(), namespace.knowledgeBaseId(), namespace.documentId());
    }

    private String join(List<Long> values) {
        return values.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining("|"));
    }

    private byte[] vectorBytes(float[] vector) {
        ByteBuffer buffer = ByteBuffer.allocate(vector.length * Float.BYTES).order(ByteOrder.LITTLE_ENDIAN);
        for (float value : vector) buffer.putFloat(value);
        return buffer.array();
    }

    private byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }
}
