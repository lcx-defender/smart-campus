package com.lcx.campus.ai.port;

import java.util.Map;

public interface AgentToolPort {

    String name();

    boolean writeOperation();

    ToolResult execute(Map<String, Object> parameters);

    record ToolResult(boolean success, String message, Object data) {
    }
}
