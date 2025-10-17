#!/bin/bash
# Redorient Backend Test Script
# Tests both MCP Server and API endpoints

BASE_URL="http://localhost:3002"
MCP_URL="${BASE_URL}/mcp"
API_URL="${BASE_URL}/api"

echo "=========================================="
echo "Testing Redorient Backend"
echo "=========================================="
echo ""

# Test 1: MCP Health Check
echo "1. MCP Health Check"
curl -s ${MCP_URL}/health
echo -e "\n"

# Test 2: Initialize MCP
echo "2. Initialize MCP"
curl -s -X POST ${MCP_URL} \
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
  }' | jq -r '.result.serverInfo.name'
echo -e "\n"

# Test 3: List MCP Tools
echo "3. List MCP Tools"
curl -s -X POST ${MCP_URL} \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/list","params":{}}' \
  | jq -r '.result.tools[].name'
echo ""

# Test 4: Add Tool
echo "4. Test Add Tool (5 + 3)"
curl -s -X POST ${MCP_URL} \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 3,
    "method": "tools/call",
    "params": {
      "name": "add",
      "arguments": {"a": 5, "b": 3}
    }
  }' | jq -r '.result.content'
echo ""

# Test 5: Create Note
echo "5. Create Note"
curl -s -X POST ${MCP_URL} \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 4,
    "method": "tools/call",
    "params": {
      "name": "create_note",
      "arguments": {
        "title": "Test Note",
        "content": "This is a test note from MCP server"
      }
    }
  }' | jq -r '.result.content'
echo ""

# Test 6: Get Note
echo "6. Get Note"
curl -s -X POST ${MCP_URL} \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 5,
    "method": "tools/call",
    "params": {
      "name": "get_note",
      "arguments": {"title": "Test Note"}
    }
  }' | jq -r '.result.content'
echo ""

# Test 7: Increment Counter
echo "7. Increment Counter"
curl -s -X POST ${MCP_URL} \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 6,
    "method": "tools/call",
    "params": {
      "name": "increment_counter",
      "arguments": {"name": "test-counter", "increment": 5}
    }
  }' | jq -r '.result.content'
echo ""

# Test 8: List Notes
echo "8. List Notes"
curl -s -X POST ${MCP_URL} \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 7,
    "method": "tools/call",
    "params": {
      "name": "list_notes",
      "arguments": {}
    }
  }' | jq -r '.result.content'
echo ""

echo "=========================================="
echo "Testing API Endpoints"
echo "=========================================="
echo ""

# Test 9: API Health Check
echo "9. API Health Check"
curl -s ${API_URL}/search/health | jq -r '.status'
echo ""

# Test 10: Search API
echo "10. Search API"
curl -s "${API_URL}/search?keyword=test" | jq -r '.message'
echo ""

echo "=========================================="
echo "All tests completed!"
echo "=========================================="
