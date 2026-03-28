package com.example.travelmcp.mcp;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record McpRpcError(int code, String message, Object data) {
}
