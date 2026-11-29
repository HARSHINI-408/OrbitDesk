package com.orbitdesk.service;

import com.orbitdesk.dto.TicketDtos.*;
import com.orbitdesk.model.*;
import com.orbitdesk.repository.TicketRepository;
import com.orbitdesk.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class TicketService {
    private final TicketRepository tickets;
    private final UserRepository users;

    public TicketService(TicketRepository tickets, UserRepository users) {
        this.tickets = tickets;
        this.users = users;
    }

    public Ticket create(CreateTicketRequest request, User requester) {
        Ticket ticket = new Ticket();
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setPriority(request.priority() == null ? TicketPriority.MEDIUM : request.priority());
        ticket.setRequesterId(requester.getId());
        return tickets.save(ticket);
    }

    public List<Ticket> list(User currentUser) {
        return switch (currentUser.getRole()) {
            case AGENT -> tickets.findAll();
            case ADMIN -> tickets.findAll();
            case USER -> tickets.findByRequesterId(currentUser.getId());
        };
    }

    public Ticket get(String id, User currentUser) {
        Ticket ticket = tickets.findById(id).orElseThrow(() -> new IllegalArgumentException("Ticket not found"));
        if (currentUser.getRole() == Role.ADMIN
                || currentUser.getId().equals(ticket.getRequesterId())
                || currentUser.getId().equals(ticket.getAssigneeId())) {
            return ticket;
        }
        throw new SecurityException("Not authorized to access this ticket");
    }

    public Ticket update(String id, UpdateTicketRequest request, User currentUser) {
        Ticket ticket = get(id, currentUser);
        if (currentUser.getRole() == Role.USER
                && (request.status() != null || request.priority() != null || request.assigneeId() != null)) {
            throw new SecurityException("Users may only edit ticket title and description");
        }
        if (request.title() != null) ticket.setTitle(request.title().trim());
        if (request.description() != null) ticket.setDescription(request.description().trim());
        if (request.status() != null) ticket.setStatus(request.status());
        if (request.priority() != null) ticket.setPriority(request.priority());
        if (request.assigneeId() != null) ticket.setAssigneeId(validateAssignee(request.assigneeId()));
        ticket.setUpdatedAt(Instant.now());
        return tickets.save(ticket);
    }

    public Ticket assign(String id, AssignTicketRequest request, User currentUser) {
        if (currentUser.getRole() == Role.USER) {
            throw new SecurityException("Only agents and administrators may assign tickets");
        }
        Ticket ticket = tickets.findById(id).orElseThrow(() -> new IllegalArgumentException("Ticket not found"));
        ticket.setAssigneeId(validateAssignee(request.assigneeId()));
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        ticket.setUpdatedAt(Instant.now());
        return tickets.save(ticket);
    }

    public Ticket comment(String id, CommentRequest request, User currentUser) {
        Ticket ticket = get(id, currentUser);
        ticket.getComments().add(new TicketComment(currentUser.getId(), request.body().trim()));
        ticket.setUpdatedAt(Instant.now());
        return tickets.save(ticket);
    }

    public void delete(String id, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators may delete tickets");
        }
        if (!tickets.existsById(id)) {
            throw new IllegalArgumentException("Ticket not found");
        }
        tickets.deleteById(id);
    }

    private String validateAssignee(String assigneeId) {
        if (assigneeId == null || assigneeId.isBlank()) return null;
        User assignee = users.findById(assigneeId)
                .orElseThrow(() -> new IllegalArgumentException("Assignee not found"));
        if (assignee.getRole() == Role.USER) {
            throw new IllegalArgumentException("Assignee must have AGENT or ADMIN role");
        }
        return assignee.getId();
    }
}
