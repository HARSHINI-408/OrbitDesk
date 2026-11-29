package com.orbitdesk.controller;

import com.orbitdesk.dto.TicketDtos.*;
import com.orbitdesk.model.Ticket;
import com.orbitdesk.model.User;
import com.orbitdesk.security.UserPrincipal;
import com.orbitdesk.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket create(@Valid @RequestBody CreateTicketRequest request,
                         @AuthenticationPrincipal UserPrincipal principal) {
        return ticketService.create(request, principal.user());
    }

    @GetMapping
    public List<Ticket> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ticketService.list(principal.user());
    }

    @GetMapping("/{id}")
    public Ticket get(@PathVariable String id, @AuthenticationPrincipal UserPrincipal principal) {
        return ticketService.get(id, principal.user());
    }

    @PutMapping("/{id}")
    public Ticket update(@PathVariable String id, @RequestBody UpdateTicketRequest request,
                         @AuthenticationPrincipal UserPrincipal principal) {
        return ticketService.update(id, request, principal.user());
    }

    @PostMapping("/{id}/assign")
    public Ticket assign(@PathVariable String id, @RequestBody AssignTicketRequest request,
                         @AuthenticationPrincipal UserPrincipal principal) {
        return ticketService.assign(id, request, principal.user());
    }

    @PostMapping("/{id}/comments")
    public Ticket comment(@PathVariable String id, @Valid @RequestBody CommentRequest request,
                          @AuthenticationPrincipal UserPrincipal principal) {
        return ticketService.comment(id, request, principal.user());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @AuthenticationPrincipal UserPrincipal principal) {
        ticketService.delete(id, principal.user());
    }
}
