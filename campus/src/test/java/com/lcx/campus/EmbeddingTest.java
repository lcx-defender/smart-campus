package com.lcx.campus;

import com.lcx.campus.utils.VectorDistanceUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EmbeddingTest {
    @Test
    @Disabled("依赖本地 PDF、外部 Embedding 服务和向量库，按需在集成环境手动开启")
    public void testVectorStore() {
    }

    @Test
    @Disabled("依赖外部 Embedding 服务，按需在集成环境手动开启")
    void testContextLoad() {
    }

    @Test
    void contextLoads() {
        float[] queryVector = new float[]{1.0F, 0.0F, 0.0F};
        float[] sameVector = new float[]{1.0F, 0.0F, 0.0F};
        float[] otherVector = new float[]{0.0F, 1.0F, 0.0F};

        assertEquals(0.0, VectorDistanceUtils.euclideanDistance(queryVector, sameVector));
        assertTrue(VectorDistanceUtils.euclideanDistance(queryVector, otherVector) > 0);
        assertEquals(1.0, VectorDistanceUtils.cosineDistance(queryVector, sameVector));
        assertEquals(0.0, VectorDistanceUtils.cosineDistance(queryVector, otherVector));
    }
}
