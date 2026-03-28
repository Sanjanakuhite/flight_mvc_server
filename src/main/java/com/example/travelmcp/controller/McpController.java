package com.example.travelmcp.controller;

import com.example.travelmcp.mcp.McpRpcRequest;
import com.example.travelmcp.mcp.McpRpcResponse;
import com.example.travelmcp.service.McpToolService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/mcp")
@CrossOrigin(origins = "*")
public class McpController {

    private final McpToolService toolService;
    private final ObjectMapper objectMapper;

    public McpController(McpToolService toolService, ObjectMapper objectMapper) {
        this.toolService = toolService;
        this.objectMapper = objectMapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> info() {
        return Map.of(
                "name", "travel-mcp-wrapper",
                "message", "POST JSON-RPC requests to this endpoint.",
                "supportedMethods", new String[]{"initialize", "notifications/initialized", "tools/list", "tools/call"}
        );
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> handle(@RequestBody McpRpcRequest request) {
        if (request == null || request.method() == null) {
            return ResponseEntity.badRequest().body(McpRpcResponse.error(null, -32600, "Invalid Request"));
        }

        try {
            return switch (request.method()) {
                case "initialize" -> ResponseEntity.ok(McpRpcResponse.ok(request.id(), toolService.initialize()));
                case "notifications/initialized" -> ResponseEntity.accepted().build();
                case "tools/list" -> ResponseEntity.ok(McpRpcResponse.ok(request.id(), toolService.listTools()));
                case "tools/call" -> ResponseEntity.ok(McpRpcResponse.ok(request.id(), handleToolCall(request.params())));
                default -> ResponseEntity.ok(McpRpcResponse.error(request.id(), -32601, "Method not found: " + request.method()));
            };
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.ok(McpRpcResponse.error(request.id(), -32602, ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.ok(McpRpcResponse.error(request.id(), -32603, ex.getMessage()));
        }
    }

    private Map<String, Object> handleToolCall(JsonNode paramsNode) {
        if (paramsNode == null || paramsNode.isNull()) {
            throw new IllegalArgumentException("tools/call params are required");
        }
        JsonNode nameNode = paramsNode.get("name");
        if (nameNode == null || nameNode.asText().isBlank()) {
            throw new IllegalArgumentException("Tool name is required");
        }
        JsonNode argumentsNode = paramsNode.get("arguments");
        Map<String, Object> arguments = argumentsNode == null || argumentsNode.isNull()
                ? Collections.emptyMap()
                : objectMapper.convertValue(argumentsNode, new TypeReference<>() {});
        return toolService.callTool(nameNode.asText(), arguments);
    }
}
