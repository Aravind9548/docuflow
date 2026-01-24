package com.docuflow.api.controller;

import com.docuflow.api.dto.TicketRequest; // <--- This was missing!
import com.docuflow.api.entity.Ticket;
import com.docuflow.api.repository.TicketRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketRepository ticketRepository;
    // We updated this to use TicketRequest instead of String
    private final KafkaTemplate<String, TicketRequest> kafkaTemplate;

    // Constructor Injection
    public TicketController(TicketRepository ticketRepository, KafkaTemplate<String, TicketRequest> kafkaTemplate) {
        this.ticketRepository = ticketRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    // POST: Create a Ticket
    @PostMapping("/generate")
    public Ticket generateTicket(@RequestParam String userId) {
        // 1. Save to DB
        Ticket ticket = new Ticket();
        ticket.setUserId(userId);
        ticket.setStatus("OPEN");
        ticket.setCreatedAt(LocalDateTime.now());
        Ticket savedTicket = ticketRepository.save(ticket);

        // 2. Create the DTO (Data Transfer Object)
        TicketRequest message = new TicketRequest(savedTicket.getId(), userId, "INVOICE");

        // 3. Send the OBJECT to Kafka
        kafkaTemplate.send("docuflow.generation.requests", message);

        return savedTicket;
    }

    // GET: Read a Ticket
    @GetMapping("/{id}")
    public Ticket getTicket(@PathVariable Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with ID: " + id));
    }
}