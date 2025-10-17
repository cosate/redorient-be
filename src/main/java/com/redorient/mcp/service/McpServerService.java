package com.redorient.mcp.service;

import com.redorient.mcp.model.*;
import com.redorient.mcp.service.tools.AddTool;
import com.redorient.mcp.service.tools.CounterTool;
import com.redorient.mcp.service.tools.NoteTool;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * MCP Server Service - Handles MCP protocol requests
 */
@Service
public class McpServerService {
    
    private final Map<String, McpToolHandler> toolHandlers = new HashMap<>();
    private final Map<String, String> serverInfo = new HashMap<>();
    
    public McpServerService(AddTool addTool, CounterTool counterTool) {
        // Register tools
        registerTool(addTool);
        registerTool(counterTool);
        
        // Register note tools (they share state)
        NoteTool createNoteTool = NoteTool.createNote();
        NoteTool getNoteTool = NoteTool.getNote();
        NoteTool listNoteTool = NoteTool.listNotes();
        
        toolHandlers.put("create_note", createNoteTool);
        toolHandlers.put("get_note", getNoteTool);
        toolHandlers.put("list_notes", listNoteTool);
        
        // Server info
        serverInfo.put("name", "redorient-mcp-server");
        serverInfo.put("version", "1.0.0");
        serverInfo.put("protocolVersion", "2024-11-05");
    }
    
    private void registerTool(McpToolHandler handler) {
        McpTool tool = handler.getToolDefinition();
        toolHandlers.put(tool.getName(), handler);
    }
    
    /**
     * Handle JSON-RPC request
     */
    public JsonRpcResponse handleRequest(JsonRpcRequest request) {
        String method = request.getMethod();
        
        try {
            Object result = switch (method) {
                case "initialize" -> handleInitialize(request.getParams());
                case "tools/list" -> handleListTools();
                case "tools/call" -> handleCallTool(request.getParams());
                default -> throw new Exception("Method not found: " + method);
            };
            
            return new JsonRpcResponse(request.getId(), result);
        } catch (Exception e) {
            JsonRpcError error = new JsonRpcError(
                    JsonRpcError.INTERNAL_ERROR,
                    e.getMessage()
            );
            return new JsonRpcResponse(request.getId(), error);
        }
    }
    
    /**
     * Handle initialize request
     */
    private Map<String, Object> handleInitialize(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("protocolVersion", "2024-11-05");
        result.put("serverInfo", serverInfo);
        
        Map<String, Object> capabilities = new HashMap<>();
        Map<String, Object> toolsCapability = new HashMap<>();
        capabilities.put("tools", toolsCapability);
        result.put("capabilities", capabilities);
        
        return result;
    }
    
    /**
     * Handle list tools request
     */
    private Map<String, Object> handleListTools() {
        List<McpTool> tools = toolHandlers.values().stream()
                .map(McpToolHandler::getToolDefinition)
                .distinct()
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("tools", tools);
        return result;
    }
    
    /**
     * Handle call tool request
     */
    private Map<String, Object> handleCallTool(Map<String, Object> params) throws Exception {
        String toolName = (String) params.get("name");
        @SuppressWarnings("unchecked")
        Map<String, Object> arguments = (Map<String, Object>) params.get("arguments");
        
        if (toolName == null) {
            throw new Exception("Tool name is required");
        }
        
        McpToolHandler handler = toolHandlers.get(toolName);
        if (handler == null) {
            throw new Exception("Tool not found: " + toolName);
        }
        
        McpToolResult toolResult = handler.execute(arguments != null ? arguments : new HashMap<>());
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", toolResult.getContent());
        if (Boolean.TRUE.equals(toolResult.getIsError())) {
            result.put("isError", true);
        }
        
        return result;
    }
}
