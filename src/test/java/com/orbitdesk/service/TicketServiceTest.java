package com.orbitdesk.service;

import com.orbitdesk.dto.TicketDtos;
import com.orbitdesk.model.*;
import com.orbitdesk.repository.TicketRepository;
import com.orbitdesk.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {
    @Mock
    TicketRepository tickets;
    @Mock
    UserRepository users;
    @InjectMocks
    TicketService service;

    @Test
    void createSetsRequesterAndDefaultsPriority() {
        User requester = user("user-1", Role.USER);
        when(tickets.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = service.create(
                new TicketDtos.CreateTicketRequest("Printer issue", "Printer does not print", null),
                requester);

        assertEquals("Printer issue", result.getTitle());
        assertEquals("user-1", result.getRequesterId());
        assertEquals(TicketPriority.MEDIUM, result.getPriority());
    }

    @Test
    void userCannotAssignTicket() {
        User user = user("user-1", Role.USER);

        assertThrows(SecurityException.class, () ->
                service.assign("ticket-1",
                        new TicketDtos.AssignTicketRequest("agent-1"), user));
    }

    @Test
    void agentCanAssignTicket() {
        User agent = user("agent-1", Role.AGENT);
        User assignee = user("agent-2", Role.AGENT);
        Ticket ticket = new Ticket();
        ticket.setId("ticket-1");

        when(tickets.findById("ticket-1")).thenReturn(Optional.of(ticket));
        when(users.findById("agent-2")).thenReturn(Optional.of(assignee));
        when(tickets.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = service.assign("ticket-1",
                new TicketDtos.AssignTicketRequest("agent-2"), agent);

        assertEquals("agent-2", result.getAssigneeId());
        assertEquals(TicketStatus.IN_PROGRESS, result.getStatus());
    }

    private User user(String id, Role role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        return user;
    }
}
