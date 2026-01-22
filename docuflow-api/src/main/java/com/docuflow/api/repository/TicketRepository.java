package com.docuflow.api.repository;

import com.docuflow.api.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // Spring Data JPA automatically generates SQL for save(), findById(), etc.
}