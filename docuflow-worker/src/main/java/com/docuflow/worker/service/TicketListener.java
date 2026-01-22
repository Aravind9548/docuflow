package com.docuflow.worker.service;

import com.docuflow.worker.entity.Ticket;
import com.docuflow.worker.repository.TicketRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import io.awspring.cloud.s3.S3Template;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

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

    // Constructor Injection (Spring automatically gives us the Repository and S3 Tool)
    public TicketListener(TicketRepository ticketRepository, S3Template s3Template) {
        this.ticketRepository = ticketRepository;
        this.s3Template = s3Template;
    }

    @KafkaListener(topics = "docuflow.generation.requests", groupId = "docuflow-worker-group")
    public void processTicket(String message) {
        System.out.println("👷 WORKER: Received Task -> " + message);

        try {
            // 1. Parse ID
            String ticketIdStr = message.replaceAll("[^0-9]", "");
            Long ticketId = Long.parseLong(ticketIdStr);
            String fileName = "ticket_" + ticketId + ".pdf";

            // 2. Generate PDF Locally
            Document document = new Document();
            File pdfFile = new File(fileName);
            PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
            document.open();
            document.add(new Paragraph("DOCUFLOW TICKET SYSTEM"));
            document.add(new Paragraph("Ticket ID: " + ticketId));
            document.add(new Paragraph("Status: COMPLETED"));
            document.close();

            // 3. Upload to AWS S3
            System.out.println("☁️ Uploading to S3...");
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
import org.springframework.beans.factory.annotation.Autowired;