package com.redorient.mcp.service.tools;

import com.redorient.mcp.model.McpTool;
import com.redorient.mcp.model.McpToolResult;
import com.redorient.mcp.service.McpToolHandler;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Note Management Tools - Create, get, and list notes
 */
@Component
public class NoteTool implements McpToolHandler {
    
    // Shared notes storage across all instances
    private static final Map<String, String> notes = new ConcurrentHashMap<>();
    private final String toolName;
    
    public NoteTool() {
        this.toolName = "create_note";
    }
    
    public NoteTool(String toolName) {
        this.toolName = toolName;
    }
    
    @Override
    public McpTool getToolDefinition() {
        if ("create_note".equals(toolName)) {
            return getCreateNoteDefinition();
        } else if ("get_note".equals(toolName)) {
            return getGetNoteDefinition();
        } else if ("list_notes".equals(toolName)) {
            return getListNotesDefinition();
        }
        return null;
    }
    
    private McpTool getCreateNoteDefinition() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<>();
        Map<String, Object> titleProperty = new HashMap<>();
        titleProperty.put("type", "string");
        titleProperty.put("description", "Note title");
        properties.put("title", titleProperty);
        
        Map<String, Object> contentProperty = new HashMap<>();
        contentProperty.put("type", "string");
        contentProperty.put("description", "Note content");
        properties.put("content", contentProperty);
        
        schema.put("properties", properties);
        schema.put("required", new String[]{"title", "content"});
        
        return McpTool.builder()
                .name("create_note")
                .description("Create a new note")
                .inputSchema(schema)
                .build();
    }
    
    private McpTool getGetNoteDefinition() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<>();
        Map<String, Object> titleProperty = new HashMap<>();
        titleProperty.put("type", "string");
        titleProperty.put("description", "Note title");
        properties.put("title", titleProperty);
        
        schema.put("properties", properties);
        schema.put("required", new String[]{"title"});
        
        return McpTool.builder()
                .name("get_note")
                .description("Get a note by title")
                .inputSchema(schema)
                .build();
    }
    
    private McpTool getListNotesDefinition() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        schema.put("properties", new HashMap<>());
        
        return McpTool.builder()
                .name("list_notes")
                .description("List all note titles")
                .inputSchema(schema)
                .build();
    }
    
    @Override
    public McpToolResult execute(Map<String, Object> params) {
        if ("create_note".equals(toolName)) {
            return executeCreateNote(params);
        } else if ("get_note".equals(toolName)) {
            return executeGetNote(params);
        } else if ("list_notes".equals(toolName)) {
            return executeListNotes(params);
        }
        return McpToolResult.error("Unknown tool: " + toolName);
    }
    
    private McpToolResult executeCreateNote(Map<String, Object> params) {
        try {
            String title = (String) params.get("title");
            String content = (String) params.get("content");
            
            if (title == null || title.isEmpty()) {
                return McpToolResult.error("Parameter 'title' is required");
            }
            if (content == null) {
                return McpToolResult.error("Parameter 'content' is required");
            }
            
            notes.put(title, content);
            return McpToolResult.success("Note '" + title + "' created successfully");
        } catch (Exception e) {
            return McpToolResult.error("Error creating note: " + e.getMessage());
        }
    }
    
    private McpToolResult executeGetNote(Map<String, Object> params) {
        try {
            String title = (String) params.get("title");
            
            if (title == null || title.isEmpty()) {
                return McpToolResult.error("Parameter 'title' is required");
            }
            
            String content = notes.get(title);
            if (content == null) {
                return McpToolResult.error("Note '" + title + "' not found");
            }
            
            return McpToolResult.success(content);
        } catch (Exception e) {
            return McpToolResult.error("Error getting note: " + e.getMessage());
        }
    }
    
    private McpToolResult executeListNotes(Map<String, Object> params) {
        try {
            if (notes.isEmpty()) {
                return McpToolResult.success("No notes available");
            }
            
            String noteList = String.join(", ", notes.keySet());
            return McpToolResult.success("Available notes: " + noteList);
        } catch (Exception e) {
            return McpToolResult.error("Error listing notes: " + e.getMessage());
        }
    }
    
    // Static methods to create instances for each tool type
    public static NoteTool createNote() {
        return new NoteTool("create_note");
    }
    
    public static NoteTool getNote() {
        return new NoteTool("get_note");
    }
    
    public static NoteTool listNotes() {
        return new NoteTool("list_notes");
    }
}
