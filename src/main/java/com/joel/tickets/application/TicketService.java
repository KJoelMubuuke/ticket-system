package com.joel.tickets.application;

import com.joel.tickets.domain.DomainException;
import com.joel.tickets.domain.Ticket;
import com.joel.tickets.domain.TicketCategory;
import com.joel.tickets.domain.TicketPriority;
import com.joel.tickets.domain.TicketRepository;
import com.joel.tickets.domain.TicketStatus;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

/** Everything a call-centre agent can do with tickets. */
public class TicketService {

    private final TicketRepository tickets;
    private final Clock clock;

    public TicketService(TicketRepository tickets, Clock clock) {
        this.tickets = tickets;
        this.clock = clock;
    }

    public Ticket open(String title, String description, TicketCategory category, TicketPriority priority) {
        return tickets.add(Ticket.open(title, description, category, priority, LocalDateTime.now(clock)));
    }

    public Ticket find(long id) {
        return tickets.findById(id).orElseThrow(() -> notFound(id));
    }

    public List<Ticket> all() {
        return tickets.findAll();
    }

    public List<Ticket> search(String keyword) {
        return tickets.search(keyword);
    }

    public Ticket edit(long id, String title, String description, TicketCategory category, TicketPriority priority) {
        return change(id, ticket -> ticket.edit(title, description, category, priority));
    }

    public Ticket moveTo(long id, TicketStatus status) {
        return change(id, ticket -> ticket.moveTo(status));
    }

    public void delete(long id) {
        if (!tickets.delete(id)) {
            throw notFound(id);
        }
    }

    private Ticket change(long id, Consumer<Ticket> change) {
        return tickets.update(id, change).orElseThrow(() -> notFound(id));
    }

    private static DomainException notFound(long id) {
        return new DomainException("There is no ticket with ID " + id);
    }
}
