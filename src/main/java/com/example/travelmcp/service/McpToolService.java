package com.example.travelmcp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class McpToolService {

    private final RapidApiFlightService flightService;
    private final ObjectMapper objectMapper;

    public McpToolService(RapidApiFlightService flightService, ObjectMapper objectMapper) {
        this.flightService = flightService;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> initialize() {
        Map<String, Object> capabilities = new LinkedHashMap<>();
        capabilities.put("tools", Map.of("listChanged", false));

        return Map.of(
                "protocolVersion", "2025-03-26",
                "capabilities", capabilities,
                "serverInfo", Map.of(
                        "name", "travel-mcp-wrapper",
                        "version", "1.0.0"
                )
        );
    }

    public Map<String, Object> listTools() {
        return Map.of("tools", List.of(
                autocompleteTool(),
                searchOneWayTool(),
                healthTool()
        ));
    }

    public Map<String, Object> callTool(String name, Map<String, Object> arguments) {
        Object payload;
        switch (name) {
            case "health_check" -> payload = Map.of(
                    "status", "UP",
                    "server", "travel-mcp-wrapper",
                    "message", "MCP server is reachable"
            );
            case "flight_autocomplete" -> payload = flightService.autocomplete(arguments);
            case "flight_search_oneway" -> payload = flightService.searchOneWay(arguments);
            default -> throw new IllegalArgumentException("Unknown tool: " + name);
        }

        return Map.of("content", List.of(Map.of(
                "type", "text",
                "text", toJson(payload)
        )));
    }

    private Map<String, Object> autocompleteTool() {
        return Map.of(
                "name", "flight_autocomplete",
                "title", "Flight autocomplete",
                "description", "Use this to convert a city or airport search string into provider-specific airport or city IDs before searching flights.",
                "inputSchema", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "query", Map.of(
                                        "type", "string",
                                        "description", "City or airport search text, for example Hyderabad or Goa"
                                ),
                                "locale", Map.of(
                                        "type", "string",
                                        "description", "Optional locale, for example en-US"
                                ),
                                "market", Map.of(
                                        "type", "string",
                                        "description", "Optional market, for example IN"
                                )
                        ),
                        "required", List.of("query"),
                        "additionalProperties", true
                )
        );
    }

    private Map<String, Object> searchOneWayTool() {
        Map<String, Object> properties = new LinkedHashMap<>();

        properties.put("fromId", prop("string", "Provider-specific origin city or airport ID from autocomplete"));
        properties.put("toId", prop("string", "Provider-specific destination city or airport ID from autocomplete"));
        properties.put("departDate", prop("string", "Departure date in YYYY-MM-DD format"));
        properties.put("adults", prop("integer", "Number of adult travelers"));
        properties.put("children", prop("integer", "Optional number of child travelers"));
        properties.put("infants", prop("integer", "Optional number of infant travelers"));
        properties.put("cabinClass", propWithEnum("string", "Travel cabin class",
                List.of("ECONOMY", "PREMIUM_ECONOMY", "BUSINESS", "FIRST")));
        properties.put("currencyCode", prop("string", "Optional currency, for example INR"));
        properties.put("market", prop("string", "Optional market, for example IN"));
        properties.put("locale", prop("string", "Optional locale, for example en-US"));
        properties.put("sortBy", prop("string", "Optional sort mode if supported by provider"));
        properties.put("pageNo", prop("integer", "Optional page number"));
        properties.put("stops", prop("string", "Optional filter for stops"));
        properties.put("allowNearbyAirports", prop("boolean", "Optional nearby airport flag"));

        Map<String, Object> extraParams = new LinkedHashMap<>();
        extraParams.put("type", "object");
        extraParams.put("description", "Optional extra provider query params that should be forwarded as-is");
        extraParams.put("additionalProperties", true);

        properties.put("extraParams", extraParams);

        Map<String, Object> inputSchema = new LinkedHashMap<>();
        inputSchema.put("type", "object");
        inputSchema.put("properties", properties);
        inputSchema.put("required", List.of("fromId", "toId", "departDate", "adults"));
        inputSchema.put("additionalProperties", true);

        return Map.of(
                "name", "flight_search_oneway",
                "title", "Search one-way flights",
                "description", "Use this after autocomplete. Searches one-way flights using real RapidAPI data. If the provider needs additional query params, put them in extraParams.",
                "inputSchema", inputSchema
        );
    }

    private Map<String, Object> healthTool() {
        return Map.of(
                "name", "health_check",
                "title", "Health check",
                "description", "Use this to confirm the MCP server is reachable before calling flight tools.",
                "inputSchema", Map.of(
                        "type", "object",
                        "properties", Map.of(),
                        "additionalProperties", false
                )
        );
    }

    private static Map<String, Object> prop(String type, String description) {
        return Map.of("type", type, "description", description);
    }

    private static Map<String, Object> propWithEnum(String type, String description, List<String> values) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", type);
        map.put("description", description);
        map.put("enum", values);
        return map;
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize tool result", e);
        }
    }
}