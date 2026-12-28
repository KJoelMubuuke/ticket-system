package com.joel.tickets.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

/** A customer's support request. It changes only through the methods here. */
@Entity
@Table(name = "tickets")
public class Ticket {

    public static final int MAX_TITLE = 255;
    public static final int MAX_DESCRIPTION = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String title;

    @Column(length = MAX_DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    protected Ticket() {
        // required by Hibernate
    }

    /** Every ticket starts open. */
    public static Ticket open(String title, String description, TicketCategory category,
                              TicketPriority priority, LocalDateTime now) {
        Ticket ticket = new Ticket();
        ticket.status = TicketStatus.OPEN;
        ticket.createdDate = now;
        ticket.edit(title, description, category, priority);
        return ticket;
    }

    public final void edit(String title, String description, TicketCategory category, TicketPriority priority) {
        if (status == TicketStatus.CLOSED) {
            throw new DomainException("A closed ticket cannot be changed");
        }
        String newTitle = text(title, "Title", MAX_TITLE);
        String newDescription = text(description, "Description", MAX_DESCRIPTION);
        this.category = Objects.requireNonNull(category, "category");
        this.priority = Objects.requireNonNull(priority, "priority");
        this.title = newTitle;
        this.description = newDescription;
    }

    public void moveTo(TicketStatus next) {
        if (!status.canBecome(next)) {
            throw new DomainException("A ticket cannot go from " + status + " to " + next);
        }
        status = next;
    }

    private static String text(String value, String name, int max) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty() || trimmed.length() > max) {
            throw new DomainException(name + " must be 1 to " + max + " characters");
        }
        return trimmed;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketCategory getCategory() { return category; }
    public TicketPriority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }
    public LocalDateTime getCreatedDate() { return createdDate; }
}
