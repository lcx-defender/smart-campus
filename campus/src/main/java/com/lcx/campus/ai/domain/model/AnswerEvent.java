package com.lcx.campus.ai.domain.model;

public record AnswerEvent(Integer type, Integer messageStatus, String content, RetrievalCandidate citation,
                          String errorCode) {
}
