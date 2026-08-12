package com.lcx.campus.ai.infrastructure.parser;

final class ParserTextSupport {
    private ParserTextSupport() {
    }

    static String normalize(String text) {
        return text.replace("\r\n", "\n").replace('\r', '\n')
                .replace('\u00a0', ' ').replaceAll("[\\t ]+", " ").trim();
    }
}
