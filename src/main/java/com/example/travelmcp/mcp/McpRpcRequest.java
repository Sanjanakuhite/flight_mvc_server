package com.example.travelmcp.mcp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;

@JsonIgnoreProperties(ignoreUnknown = true)
public record McpRpcRequest(
        String jsonrpc,
        JsonNode id,
        String method,
        JsonNode params
) {
}
