package com.orbitdesk.repository;

import com.orbitdesk.model.Ticket;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TicketRepository extends MongoRepository<Ticket, String> {
    List<Ticket> findByRequesterId(String requesterId);
    List<Ticket> findByAssigneeId(String assigneeId);
}
