package com.redorient.mcp.service;

import com.redorient.mcp.model.McpTool;
import com.redorient.mcp.model.McpToolResult;

import java.util.Map;

/**
 * MCP Tool Handler Interface
 */
public interface McpToolHandler {
    /**
     * Get tool definition
     */
    McpTool getToolDefinition();
    
    /**
     * Execute tool with parameters
     */
    McpToolResult execute(Map<String, Object> params);
}
