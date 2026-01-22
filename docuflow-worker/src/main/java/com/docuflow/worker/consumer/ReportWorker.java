package com.docuflow.worker.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ReportWorker {

    @KafkaListener(topics = "docuflow.generation.requests", groupId = "worker-group")
    public void consumeTicket(String ticketId) {
        System.out.println("👷 WORKER: Received Task for Ticket ID: " + ticketId);
        
        // This is where you will later add the logic:
        // 1. Fetch Ticket from DB
        // 2. Generate PDF (Thread.sleep(5000) to simulate work)
        // 3. Update DB Status to "COMPLETED"
        
        simulateHeavyWork();
    }

    private void simulateHeavyWork() {
        try {
            Thread.sleep(5000); // Simulate 5 seconds of PDF generation
            System.out.println("✅ WORKER: PDF Generation Completed!");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}