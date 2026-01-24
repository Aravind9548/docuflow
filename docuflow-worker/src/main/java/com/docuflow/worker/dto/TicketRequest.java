package com.docuflow.worker.dto;

public class TicketRequest {
    private Long ticketId;
    private String userId;
    private String documentType;

    public TicketRequest() {}

    public TicketRequest(Long ticketId, String userId, String documentType) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.documentType = documentType;
    }

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
}