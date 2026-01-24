package com.docuflow.api.dto;

// This is a plain POJO (Plain Old Java Object) - No Database annotations!
public class TicketRequest {
    private Long ticketId;
    private String userId;
    private String documentType; // e.g., "INVOICE"

    // Empty Constructor (Needed for JSON libraries)
    public TicketRequest() {}

    // Full Constructor
    public TicketRequest(Long ticketId, String userId, String documentType) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.documentType = documentType;
    }

    // Getters and Setters
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
}