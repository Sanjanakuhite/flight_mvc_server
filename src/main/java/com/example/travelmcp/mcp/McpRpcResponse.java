package com.example.travelmcp.mcp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record McpRpcResponse(
        String jsonrpc,
        JsonNode id,
        Object result,
        McpRpcError error
) {
    public static McpRpcResponse ok(JsonNode id, Object result) {
        return new McpRpcResponse("2.0", id, result, null);
    }

    public static McpRpcResponse error(JsonNode id, int code, String message) {
        return new McpRpcResponse("2.0", id, null, new McpRpcError(code, message, null));
    }
}
