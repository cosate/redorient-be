package com.redorient.mcp.controller;

import com.redorient.mcp.model.JsonRpcRequest;
import com.redorient.mcp.model.JsonRpcResponse;
import com.redorient.mcp.service.McpServerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * MCP Server Controller - Streamable HTTP Transport endpoint
 */
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*", allowCredentials = "false")
public class McpServerController {
    
    private static final Logger logger = LoggerFactory.getLogger(McpServerController.class);
    
    @Autowired
    private McpServerService mcpServerService;
    
    /**
     * Handle MCP requests via Streamable HTTP Transport
     * POST /mcp - Send requests
     */
    @PostMapping(
            value = "/mcp",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<JsonRpcResponse> handleMcpRequest(@RequestBody JsonRpcRequest request) {
        logger.info("Received MCP request: method={}, id={}", request.getMethod(), request.getId());
        
        try {
            JsonRpcResponse response = mcpServerService.handleRequest(request);
            logger.info("Sending MCP response: id={}", response.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error handling MCP request", e);
            JsonRpcResponse errorResponse = new JsonRpcResponse();
            errorResponse.setId(request.getId());
            errorResponse.setError(new com.redorient.mcp.model.JsonRpcError(
                    com.redorient.mcp.model.JsonRpcError.INTERNAL_ERROR,
                    "Internal server error: " + e.getMessage()
            ));
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/mcp/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("MCP Server is running");
    }
}
