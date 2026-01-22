package com.docuflow.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class DocuFlowApiApplication {

    public static void main(String[] args) {
        // FIX: Set timezone immediately, before Spring starts
        TimeZone.setDefault(TimeZone.getTimeZone("UTC")); 
        
        SpringApplication.run(DocuFlowApiApplication.class, args);
    }
}