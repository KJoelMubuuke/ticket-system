package com.joel.tickets.domain;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public interface TicketRepository {

    Ticket add(Ticket ticket);

    Optional<Ticket> findById(long id);

    List<Ticket> findAll();

    /** Finds tickets whose title or description contains the keyword, ignoring case. */
    List<Ticket> search(String keyword);

    /** Loads the ticket, applies the change and saves it in one transaction. Empty if there is no such ticket. */
    Optional<Ticket> update(long id, Consumer<Ticket> change);

    boolean delete(long id);
}
