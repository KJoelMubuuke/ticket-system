package com.joel.tickets.infrastructure;

import com.joel.tickets.domain.Ticket;
import com.joel.tickets.domain.TicketRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class HibernateTicketRepository implements TicketRepository {

    private final SessionFactory sessionFactory;

    public HibernateTicketRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Ticket add(Ticket ticket) {
        sessionFactory.inTransaction(session -> session.persist(ticket));
        return ticket;
    }

    @Override
    public Optional<Ticket> findById(long id) {
        return sessionFactory.fromSession(session -> Optional.ofNullable(session.get(Ticket.class, id)));
    }

    @Override
    public List<Ticket> findAll() {
        return sessionFactory.fromSession(session ->
                session.createSelectionQuery("FROM Ticket ORDER BY id", Ticket.class).list());
    }

    @Override
    public List<Ticket> search(String keyword) {
        // '!' escapes % and _, so they are searched for literally.
        String literal = keyword.trim().toLowerCase()
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return sessionFactory.fromSession(session -> session.createSelectionQuery(
                        "FROM Ticket t WHERE LOWER(t.title) LIKE :keyword ESCAPE '!' "
                                + "OR LOWER(t.description) LIKE :keyword ESCAPE '!' ORDER BY t.id", Ticket.class)
                .setParameter("keyword", "%" + literal + "%")
                .list());
    }

    @Override
    public Optional<Ticket> update(long id, Consumer<Ticket> change) {
        return sessionFactory.fromTransaction(session -> {
            Optional<Ticket> ticket = Optional.ofNullable(session.get(Ticket.class, id));
            ticket.ifPresent(change);
            return ticket;
        });
    }

    @Override
    public boolean delete(long id) {
        return sessionFactory.fromTransaction(session -> {
            Ticket ticket = session.get(Ticket.class, id);
            if (ticket == null) {
                return false;
            }
            session.remove(ticket);
            return true;
        });
    }
}
