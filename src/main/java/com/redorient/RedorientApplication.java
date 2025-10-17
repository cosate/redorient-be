package com.redorient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Redorient Backend Application
 * 
 * @author redorient
 * @version 1.0.0
 */
@SpringBootApplication
public class RedorientApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedorientApplication.class, args);
        System.out.println("\n===========================================");
        System.out.println("Redorient Backend Service Started!");
        System.out.println("===========================================");
        System.out.println("Port: 3002");
        System.out.println("MCP Server: http://localhost:3002/mcp");
        System.out.println("API Endpoints: http://localhost:3002/api/*");
        System.out.println("Health Check: http://localhost:3002/actuator/health");
        System.out.println("===========================================\n");
    }

}