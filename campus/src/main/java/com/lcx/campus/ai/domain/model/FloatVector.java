package com.lcx.campus.ai.domain.model;

public record FloatVector(float[] values) {

    public FloatVector {
        values = values.clone();
    }

    @Override
    public float[] values() {
        return values.clone();
    }
}
