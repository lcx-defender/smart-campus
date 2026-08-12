package com.lcx.campus.ai.domain.model;

public record IndexValidation(boolean valid, int actualChunkCount, String reason) {
}
