package com.joel.tickets.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TicketTest {

    private final Ticket ticket = Ticket.open(" No internet ", "Router is down", TicketCategory.TECHNICAL,
            TicketPriority.HIGH, LocalDateTime.of(2026, 1, 15, 9, 0));

    @Test
    @DisplayName("a new ticket is open and its title is trimmed")
    void newTicket() {
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertEquals("No internet", ticket.getTitle());
    }

    @Test
    @DisplayName("a ticket goes from open to closed, and closed is final")
    void lifeCycle() {
        ticket.moveTo(TicketStatus.IN_PROGRESS);
        ticket.moveTo(TicketStatus.RESOLVED);
        ticket.moveTo(TicketStatus.CLOSED);

        assertThrows(DomainException.class, () -> ticket.moveTo(TicketStatus.OPEN));
        assertThrows(DomainException.class,
                () -> ticket.edit("New", "New", TicketCategory.GENERAL, TicketPriority.LOW));
    }

    @ParameterizedTest
    @CsvSource({"OPEN,RESOLVED", "OPEN,OPEN", "IN_PROGRESS,CLOSED", "RESOLVED,OPEN"})
    @DisplayName("steps cannot be skipped")
    void invalidSteps(TicketStatus from, TicketStatus to) {
        assertFalse(from.canBecome(to));
    }

    @Test
    @DisplayName("an invalid edit changes nothing")
    void invalidEdit() {
        assertThrows(DomainException.class,
                () -> ticket.edit("New title", " ", TicketCategory.BILLING, TicketPriority.LOW));

        assertEquals("No internet", ticket.getTitle());
        assertEquals(TicketCategory.TECHNICAL, ticket.getCategory());
    }
}
