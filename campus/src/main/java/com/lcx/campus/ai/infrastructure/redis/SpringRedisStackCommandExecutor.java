package com.lcx.campus.ai.infrastructure.redis;

import com.lcx.campus.ai.domain.model.AuthorizedSearchRequest;
import com.lcx.campus.ai.domain.model.IndexChunk;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import com.lcx.campus.ai.domain.model.FloatVector;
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
                    "status", "NUMERIC", "chunk_id", "TAG", "school_wide", "TAG", "roles", "TAG", "SEPARATOR", "|", "departments", "TAG",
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
        values.put(bytes("chunk_id"), bytes(chunk.chunkId()));
        values.put(bytes("school_wide"), bytes(chunk.isSchoolWide().toString()));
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
    public List<RetrievalCandidate> search(AuthorizedSearchRequest request, FloatVector queryVector) {
        if (request.knowledgeBaseIds().isEmpty()) return List.of();
        String filter = authorizationFilter(request);
        List<RetrievalCandidate> vector = new ArrayList<>();
        List<RetrievalCandidate> keyword = new ArrayList<>();
        java.util.Set<String> pointers = redis.opsForSet().members("ai:active:tenant:" + request.tenantId());
        if (pointers == null) return List.of();
        for (String pointer : pointers) {
            String indexName = redis.opsForValue().get(pointer);
            if (indexName == null) continue;
            vector.addAll(parseSearch(executeBytes("FT.SEARCH", bytes(indexName), bytes(filter + "=>[KNN "
                            + request.vectorTopK() + " @vector $query_vector AS vector_score]"),
                    bytes("PARAMS"), bytes("2"), bytes("query_vector"), vectorBytes(queryVector.values()),
                    bytes("SORTBY"), bytes("vector_score"), bytes("RETURN"), bytes("9"),
                    bytes("chunk_id"), bytes("kb"), bytes("document"), bytes("version"), bytes("content"),
                    bytes("page"), bytes("section"), bytes("vector_score"), bytes("status"),
                    bytes("DIALECT"), bytes("2")), true));
            keyword.addAll(parseSearch(execute("FT.SEARCH", indexName,
                    filter + " " + escapeText(request.query()), "LIMIT", "0", String.valueOf(request.keywordTopK()),
                    "WITHSCORES", "RETURN", "7", "chunk_id", "kb", "document", "version", "content", "page", "section"), false));
        }
        return new com.lcx.campus.ai.domain.service.ReciprocalRankFusion(60)
                .fuse(vector, keyword, request.vectorTopK() + request.keywordTopK());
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

    private Object executeBytes(String command, byte[]... arguments) {
        return redis.execute((RedisCallback<Object>) connection -> connection.execute(command, arguments));
    }

    private String authorizationFilter(AuthorizedSearchRequest request) {
        String kb = request.knowledgeBaseIds().stream().map(String::valueOf)
                .collect(java.util.stream.Collectors.joining("|"));
        List<String> scopes = new ArrayList<>();
        scopes.add("@school_wide:{1}");
        if (!request.roleIds().isEmpty()) scopes.add("@roles:{" + join(request.roleIds()) + "}");
        if (!request.deptIds().isEmpty()) scopes.add("@departments:{" + join(request.deptIds()) + "}");
        return "@tenant:{%d} @kb:{%s} @status:[4 4] (%s)".formatted(request.tenantId(), kb,
                String.join("|", scopes));
    }

    private String escapeText(String query) {
        if (query == null) return "*";
        StringBuilder builder = new StringBuilder(query.length());
        for (char value : query.toCharArray()) {
            builder.append(Character.isLetterOrDigit(value) || Character.isWhitespace(value) ? value : ' ');
        }
        String safe = builder.toString().replaceAll("\\s+", " ").trim();
        return safe.isEmpty() ? "*" : "@content:(" + safe + ")";
    }

    private List<RetrievalCandidate> parseSearch(Object raw, boolean vector) {
        if (!(raw instanceof List<?> list) || list.size() < 2) return List.of();
        List<RetrievalCandidate> result = new ArrayList<>();
        int step = vector ? 2 : 3;
        for (int i = 1; i + step - 1 < list.size(); i += step) {
            double score = vector ? 0.0 : number(list.get(i + 1));
            Object fieldsRaw = list.get(i + step - 1);
            if (!(fieldsRaw instanceof List<?> fields)) continue;
            java.util.Map<String, String> values = new java.util.HashMap<>();
            for (int j = 0; j + 1 < fields.size(); j += 2) {
                values.put(asString(fields.get(j)), asString(fields.get(j + 1)));
            }
            if (vector) score = 1.0 - Double.parseDouble(values.getOrDefault("vector_score", "1"));
            result.add(new RetrievalCandidate(values.getOrDefault("chunk_id", asString(list.get(i))),
                    Long.valueOf(values.get("kb")),
                    Long.valueOf(values.get("document")), Integer.valueOf(values.get("version")),
                    values.get("content"), integer(values.get("page")), values.get("section"), score));
        }
        return result;
    }

    private String asString(Object value) {
        return value instanceof byte[] bytes ? new String(bytes, StandardCharsets.UTF_8) : String.valueOf(value);
    }

    private double number(Object value) { return Double.parseDouble(asString(value)); }
    private Integer integer(String value) { return value == null ? null : Integer.valueOf(value); }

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
