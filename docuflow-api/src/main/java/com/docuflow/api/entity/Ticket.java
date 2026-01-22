package com.docuflow.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "tickets")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;
    private String status; // OPEN, PROCESSING, COMPLETED
    private String s3Url;  // Where the PDF will be
    
    private LocalDateTime createdAt = LocalDateTime.now();
}