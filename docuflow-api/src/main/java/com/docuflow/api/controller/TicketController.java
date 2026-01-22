package com.docuflow.api.controller;

import com.docuflow.api.entity.Ticket;
import com.docuflow.api.repository.TicketRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    // Constructor Injection: Spring gives us both the Database and Kafka tools here
    public TicketController(TicketRepository ticketRepository, KafkaTemplate<String, String> kafkaTemplate) {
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

        // 2. Send to Kafka
        kafkaTemplate.send("docuflow.generation.requests", "Ticket ID: " + savedTicket.getId());

        return savedTicket;
    }

    // GET: Read a Ticket (This is what was missing!)
    @GetMapping("/{id}")
    public Ticket getTicket(@PathVariable Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with ID: " + id));
    }
}