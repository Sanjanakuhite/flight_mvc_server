# Travel MCP Wrapper (Spring Boot + RapidAPI)

This project is a **remote MCP server wrapper** for OpenAI Agent Builder.

Why this project exists:
- Agent Builder's MCP connection UI does **not** let you add custom headers.
- RapidAPI flight providers need custom headers like `x-rapidapi-key` and `x-rapidapi-host`.
- So this server sits in the middle:

```text
OpenAI Agent Builder -> Your MCP Server -> RapidAPI -> Real flight data
```

## What is included

- Spring Boot 3.3.2
- Java 17
- MCP endpoint at `/mcp`
- Health endpoint at `/health`
- Real RapidAPI forwarding with required headers
- Tools:
  - `health_check`
  - `flight_autocomplete`
  - `flight_search_oneway`

## Important

Before using this project:
1. Rotate/regenerate your RapidAPI key if you ever exposed it publicly.
2. Put the new key in environment variables.
3. Keep this MCP server as **No Authentication** in Agent Builder unless you add your own auth later.

## RapidAPI setup

This wrapper is preconfigured for the RapidAPI provider you selected:
- Host: `flights-scraper-real-time.p.rapidapi.com`
- Base URL: `https://flights-scraper-real-time.p.rapidapi.com`
- Autocomplete path: `/flights/auto-complete`
- Search path: `/flights/search-oneway`

If the provider changes any path or query names, update the env variables or the tool arguments.

## Environment variables

Set these before running:

```bash
export RAPIDAPI_KEY=your_rotated_key
export RAPIDAPI_HOST=flights-scraper-real-time.p.rapidapi.com
export RAPIDAPI_BASE_URL=https://flights-scraper-real-time.p.rapidapi.com
export RAPIDAPI_AUTOCOMPLETE_PATH=/flights/auto-complete
export RAPIDAPI_SEARCH_ONEWAY_PATH=/flights/search-oneway
```

On Windows PowerShell:

```powershell
$env:RAPIDAPI_KEY="your_rotated_key"
$env:RAPIDAPI_HOST="flights-scraper-real-time.p.rapidapi.com"
$env:RAPIDAPI_BASE_URL="https://flights-scraper-real-time.p.rapidapi.com"
$env:RAPIDAPI_AUTOCOMPLETE_PATH="/flights/auto-complete"
$env:RAPIDAPI_SEARCH_ONEWAY_PATH="/flights/search-oneway"
```

## Run locally

```bash
mvn spring-boot:run
```

The server starts on:

```text
http://localhost:8080
```

## Expose publicly with ngrok

Agent Builder cannot access localhost. Use ngrok:

```bash
ngrok http 8080
```

Example public URL:

```text
https://abc123.ngrok-free.app
```

Your MCP server URL in Agent Builder will be:

```text
https://abc123.ngrok-free.app/mcp
```

## Agent Builder connection

In the MCP connect popup:

- URL: `https://your-ngrok-url/mcp`
- Label: `travel_mcp`
- Authentication: **No Authentication**

After connect, refresh/import tools.

## Supported MCP methods

The `/mcp` endpoint accepts JSON-RPC requests for:
- `initialize`
- `notifications/initialized`
- `tools/list`
- `tools/call`

## Tool list

### 1. `health_check`
Use this first to confirm the server is reachable.

Arguments:
```json
{}
```

### 2. `flight_autocomplete`
Use this before searching flights.

Arguments:
```json
{
  "query": "Hyderabad",
  "locale": "en-US",
  "market": "IN"
}
```

### 3. `flight_search_oneway`
Use this after autocomplete returns provider IDs.

Arguments:
```json
{
  "fromId": "HYD",
  "toId": "GOI",
  "departDate": "2026-04-15",
  "adults": 1,
  "cabinClass": "ECONOMY",
  "currencyCode": "INR",
  "market": "IN",
  "locale": "en-US"
}
```

If the provider needs extra query params, pass them in `extraParams`:

```json
{
  "fromId": "HYD",
  "toId": "GOI",
  "departDate": "2026-04-15",
  "adults": 1,
  "extraParams": {
    "pageNo": 1,
    "sortBy": "CHEAPEST"
  }
}
```

## Example raw MCP requests

### Initialize

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc":"2.0",
    "id":1,
    "method":"initialize",
    "params":{
      "protocolVersion":"2025-03-26",
      "capabilities":{},
      "clientInfo":{"name":"manual-test","version":"1.0.0"}
    }
  }'
```

### List tools

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc":"2.0",
    "id":2,
    "method":"tools/list",
    "params":{}
  }'
```

### Call autocomplete

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc":"2.0",
    "id":3,
    "method":"tools/call",
    "params":{
      "name":"flight_autocomplete",
      "arguments":{
        "query":"Hyderabad",
        "locale":"en-US",
        "market":"IN"
      }
    }
  }'
```

### Call one-way flight search

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc":"2.0",
    "id":4,
    "method":"tools/call",
    "params":{
      "name":"flight_search_oneway",
      "arguments":{
        "fromId":"HYD",
        "toId":"GOI",
        "departDate":"2026-04-15",
        "adults":1,
        "currencyCode":"INR",
        "market":"IN",
        "locale":"en-US"
      }
    }
  }'
```

## Suggested Agent Builder flow

```text
Route Decision Agent
-> MCP: health_check
-> MCP: flight_autocomplete (origin)
-> MCP: flight_autocomplete (destination)
-> MCP: flight_search_oneway
-> Transport Compare Agent
```

## Notes about real provider behavior

- Provider-specific IDs may not be simple IATA codes. Always prefer the IDs returned by autocomplete.
- Some query parameter names may vary by provider version. This wrapper already supports forwarding extra params.
- If a request fails, check the exact RapidAPI endpoint test page and compare its query names.

## Project structure

```text
src/main/java/com/example/travelmcp
├── TravelMcpApplication.java
├── config/RapidApiProperties.java
├── controller/HealthController.java
├── controller/McpController.java
├── mcp/McpRpcError.java
├── mcp/McpRpcRequest.java
├── mcp/McpRpcResponse.java
└── service
    ├── McpToolService.java
    └── RapidApiFlightService.java
```

## What is complete vs what you may still configure

Complete in this zip:
- MCP wrapper server
- OpenAI-compatible tool listing and tool calling shape
- RapidAPI header handling in backend
- Real HTTP forwarding to your selected provider

You may still need to adjust once inside your RapidAPI dashboard:
- exact provider query parameter names for flight search
- extra optional params
- market/locale/currency values

That final provider-side check is normal because RapidAPI providers can change their request contract.
