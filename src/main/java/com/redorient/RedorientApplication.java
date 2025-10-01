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
        System.out.println("Redorient Backend Service started successfully!");
    }

}