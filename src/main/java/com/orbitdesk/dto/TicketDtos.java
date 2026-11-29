package com.orbitdesk.dto;

import com.orbitdesk.model.TicketPriority;
import com.orbitdesk.model.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class TicketDtos {
    private TicketDtos() {}

    public record CreateTicketRequest(
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 5000) String description,
            TicketPriority priority) {}

    public record UpdateTicketRequest(
            @Size(max = 200) String title,
            @Size(max = 5000) String description,
            TicketStatus status,
            TicketPriority priority,
            String assigneeId) {}

    public record AssignTicketRequest(String assigneeId) {}

    public record CommentRequest(@NotBlank @Size(max = 3000) String body) {}
}
