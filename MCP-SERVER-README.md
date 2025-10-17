# MCP Server Demo

This is a Java-based MCP (Model Context Protocol) Server implementation using Spring Boot and Streamable HTTP Transport.

## Features

- ✅ Streamable HTTP Transport on port 3002
- ✅ JSON-RPC 2.0 protocol
- ✅ 5 Demo Tools:
  - `add` - Add two numbers
  - `increment_counter` - Increment a named counter
  - `create_note` - Create a note with title and content
  - `get_note` - Get a note by title
  - `list_notes` - List all note titles

## Quick Start

### 1. Build and Run

```bash
./start-mcp-server.sh
```

Or manually:

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/redorient-be-0.0.1-SNAPSHOT.jar --spring.profiles.active=mcp
```

### 2. Test with curl

**Health Check:**
```bash
curl http://localhost:3002/mcp/health
```

**Initialize:**
```bash
curl -X POST http://localhost:3002/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "initialize",
    "params": {
      "protocolVersion": "2024-11-05",
      "capabilities": {},
      "clientInfo": {"name": "test", "version": "1.0"}
    }
  }'
```

**List Tools:**
```bash
curl -X POST http://localhost:3002/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/list",
    "params": {}
  }'
```

**Call Tool (Add):**
```bash
curl -X POST http://localhost:3002/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 3,
    "method": "tools/call",
    "params": {
      "name": "add",
      "arguments": {"a": 5, "b": 3}
    }
  }'
```

**Call Tool (Create Note):**
```bash
curl -X POST http://localhost:3002/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 4,
    "method": "tools/call",
    "params": {
      "name": "create_note",
      "arguments": {
        "title": "My Note",
        "content": "This is a test note"
      }
    }
  }'
```

**Call Tool (Increment Counter):**
```bash
curl -X POST http://localhost:3002/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 5,
    "method": "tools/call",
    "params": {
      "name": "increment_counter",
      "arguments": {
        "name": "test-counter",
        "increment": 5
      }
    }
  }'
```

## Project Structure

```
src/main/java/com/redorient/mcp/
├── McpServerApplication.java          # Standalone MCP server entry point
├── controller/
│   └── McpServerController.java       # HTTP endpoints for MCP protocol
├── model/
│   ├── JsonRpcRequest.java            # JSON-RPC request model
│   ├── JsonRpcResponse.java           # JSON-RPC response model
│   ├── JsonRpcError.java              # JSON-RPC error model
│   ├── McpTool.java                   # MCP tool definition
│   └── McpToolResult.java             # MCP tool execution result
├── service/
│   ├── McpServerService.java          # Core MCP protocol handler
│   ├── McpToolHandler.java            # Tool interface
│   └── tools/
│       ├── AddTool.java               # Add numbers tool
│       ├── CounterTool.java           # Counter tool
│       └── NoteTool.java              # Note management tools
```

## Configuration

Server runs on port 3002 with profile `mcp`.
See `application-mcp.yml` for configuration details.

## Extending

To add a new tool:

1. Create a new class implementing `McpToolHandler`
2. Implement `getToolDefinition()` and `execute()` methods
3. Add `@Component` annotation
4. Register in `McpServerService` constructor

Example:
```java
@Component
public class MyTool implements McpToolHandler {
    @Override
    public McpTool getToolDefinition() {
        // Define tool schema
    }
    
    @Override
    public McpToolResult execute(Map<String, Object> params) {
        // Implement tool logic
    }
}
```

## Notes

- This is a demo implementation for testing MCP protocol
- Data is stored in memory and will be lost on restart
- No authentication/authorization implemented
- CORS is enabled for all origins (for development only)

## Requirements

- Java 17+
- Maven 3.6+
- Spring Boot 3.1.5

## License

Same as parent project
