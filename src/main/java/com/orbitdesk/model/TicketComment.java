package com.orbitdesk.model;

import java.time.Instant;

public class TicketComment {
    private String authorId;
    private String body;
    private Instant createdAt = Instant.now();

    public TicketComment() {}
    public TicketComment(String authorId, String body) {
        this.authorId = authorId;
        this.body = body;
    }
    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
