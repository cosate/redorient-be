package com.redorient.mcp.service.tools;

import com.redorient.mcp.model.McpTool;
import com.redorient.mcp.model.McpToolResult;
import com.redorient.mcp.service.McpToolHandler;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Add Tool - Simple calculator that adds two numbers
 */
@Component
public class AddTool implements McpToolHandler {
    
    @Override
    public McpTool getToolDefinition() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<>();
        Map<String, Object> aProperty = new HashMap<>();
        aProperty.put("type", "number");
        aProperty.put("description", "First number");
        properties.put("a", aProperty);
        
        Map<String, Object> bProperty = new HashMap<>();
        bProperty.put("type", "number");
        bProperty.put("description", "Second number");
        properties.put("b", bProperty);
        
        schema.put("properties", properties);
        schema.put("required", new String[]{"a", "b"});
        
        return McpTool.builder()
                .name("add")
                .description("Add two numbers together")
                .inputSchema(schema)
                .build();
    }
    
    @Override
    public McpToolResult execute(Map<String, Object> params) {
        try {
            Number a = (Number) params.get("a");
            Number b = (Number) params.get("b");
            
            if (a == null || b == null) {
                return McpToolResult.error("Parameters 'a' and 'b' are required");
            }
            
            double result = a.doubleValue() + b.doubleValue();
            return McpToolResult.success(String.valueOf(result));
        } catch (Exception e) {
            return McpToolResult.error("Error executing add: " + e.getMessage());
        }
    }
}
