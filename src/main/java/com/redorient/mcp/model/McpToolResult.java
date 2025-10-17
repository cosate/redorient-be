package com.redorient.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MCP Tool Result
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class McpToolResult {
    @JsonProperty("content")
    private Object content;
    
    @JsonProperty("isError")
    private Boolean isError;
    
    public static McpToolResult success(String content) {
        return McpToolResult.builder()
                .content(content)
                .isError(false)
                .build();
    }
    
    public static McpToolResult error(String message) {
        return McpToolResult.builder()
                .content(message)
                .isError(true)
                .build();
    }
}
