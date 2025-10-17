package com.redorient.mcp.service.tools;

import com.redorient.mcp.model.McpTool;
import com.redorient.mcp.model.McpToolResult;
import com.redorient.mcp.service.McpToolHandler;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counter Tool - Simple counter that can be incremented
 */
@Component
public class CounterTool implements McpToolHandler {
    
    private final Map<String, Integer> counters = new ConcurrentHashMap<>();
    
    @Override
    public McpTool getToolDefinition() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<>();
        Map<String, Object> nameProperty = new HashMap<>();
        nameProperty.put("type", "string");
        nameProperty.put("description", "Counter name");
        properties.put("name", nameProperty);
        
        Map<String, Object> incrementProperty = new HashMap<>();
        incrementProperty.put("type", "number");
        incrementProperty.put("description", "Amount to increment (default: 1)");
        properties.put("increment", incrementProperty);
        
        schema.put("properties", properties);
        schema.put("required", new String[]{"name"});
        
        return McpTool.builder()
                .name("increment_counter")
                .description("Increment a named counter")
                .inputSchema(schema)
                .build();
    }
    
    @Override
    public McpToolResult execute(Map<String, Object> params) {
        try {
            String name = (String) params.get("name");
            if (name == null || name.isEmpty()) {
                return McpToolResult.error("Parameter 'name' is required");
            }
            
            int increment = 1;
            if (params.containsKey("increment")) {
                increment = ((Number) params.get("increment")).intValue();
            }
            
            int newValue = counters.merge(name, increment, Integer::sum);
            return McpToolResult.success("Counter '" + name + "' is now at: " + newValue);
        } catch (Exception e) {
            return McpToolResult.error("Error executing increment_counter: " + e.getMessage());
        }
    }
}
