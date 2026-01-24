package com.docuflow.worker.service;

import com.docuflow.worker.dto.TicketRequest;
import com.docuflow.worker.entity.Ticket;
import com.docuflow.worker.repository.TicketRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import io.awspring.cloud.s3.S3Template;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

@Service
public class TicketListener {

    private final TicketRepository ticketRepository;
    private final S3Template s3Template;

    @Value("${cloud.aws.s3.bucket}")
    private String bucketName;

    // Constructor Injection
    public TicketListener(TicketRepository ticketRepository, S3Template s3Template) {
        this.ticketRepository = ticketRepository;
        this.s3Template = s3Template;
    }

    // LISTENER: Now listens for JSON objects (TicketRequest) instead of Strings
    @RetryableTopic(
        attempts = "3",                                         // Try 3 times total
        backoff = @Backoff(delay = 1000, multiplier = 2.0),     // Wait 1s, then 2s
        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
        dltTopicSuffix = "-dlt"                                 // If it fails, move to "...-dlt"
    )
    @KafkaListener(topics = "docuflow.generation.requests", groupId = "docuflow-worker-group", containerFactory = "kafkaListenerContainerFactory")
    public void processTicket(TicketRequest request) {
        System.out.println("👷 WORKER: Received Task for User -> " + request.getUserId());
    System.out.println("👷 WORKER: Received Task for User -> " + request.getUserId());
    // Uncomment this block to test the Dead Letter Queue!
        if (request.getUserId().contains("BadUser")) {
             throw new RuntimeException("💥 Simulating a crash! Moving to DLQ...");
        }
        // -------------------------------------

        // --- SIMULATED FAILURE ---
       
        // -------------------------
        try {
            // 1. Get ID directly from the object
            Long ticketId = request.getTicketId();
            String fileName = "ticket_" + ticketId + ".pdf";

            // 2. Generate PDF Locally
            Document document = new Document();
            File pdfFile = new File(fileName);
            PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
            document.open();
            
            // Add details from the JSON object to the PDF
            document.add(new Paragraph("DOCUFLOW INVOICE"));
            document.add(new Paragraph("Ticket ID: " + ticketId));
            document.add(new Paragraph("Customer: " + request.getUserId()));
            document.add(new Paragraph("Type: " + request.getDocumentType()));
            document.add(new Paragraph("Status: COMPLETED"));
            document.close();

            // 3. Upload to AWS S3
            System.out.println("☁️ Uploading " + fileName + " to S3...");
            InputStream is = new FileInputStream(pdfFile);
            String s3Url = s3Template.upload(bucketName, fileName, is).getURL().toString();
            is.close();
            
            // Clean up local file
            pdfFile.delete(); 

            // 4. Update Database
            Ticket ticket = ticketRepository.findById(ticketId).orElseThrow();
            ticket.setStatus("COMPLETED");
            ticket.setS3Url(s3Url);
            ticketRepository.save(ticket);

            System.out.println("✅ Success! Download URL: " + s3Url);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}