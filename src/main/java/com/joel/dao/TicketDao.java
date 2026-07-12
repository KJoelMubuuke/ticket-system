package com.joel.dao;

import com.joel.entity.Ticket;
import com.joel.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class TicketDao {

    // 1. Create
    public Ticket create(Ticket ticket) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(ticket);
            transaction.commit();
            return ticket;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error creating ticket: " + e.getMessage());
            return null;
        }
    }

    // 2. View all
    public List<Ticket> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ticket> query = session.createQuery("FROM Ticket ORDER BY id", Ticket.class);
            return query.list();
        } catch (Exception e) {
            System.err.println("Error fetching tickets: " + e.getMessage());
            return List.of();
        }
    }

    // 3. View single (by id)
    public Ticket getById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Ticket.class, id);
        } catch (Exception e) {
            System.err.println("Error fetching ticket: " + e.getMessage());
            return null;
        }
    }

    // 4. Update
    public boolean update(Ticket ticket) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(ticket);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error updating ticket: " + e.getMessage());
            return false;
        }
    }

    // 5. Delete
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Ticket ticket = session.get(Ticket.class, id);
            if (ticket == null) {
                transaction.rollback();
                return false;
            }
            session.remove(ticket);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error deleting ticket: " + e.getMessage());
            return false;
        }
    }

    // 6. Search (by keyword in title or description)
    public List<Ticket> search(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ticket> query = session.createQuery(
                    "FROM Ticket t WHERE LOWER(t.name) LIKE :kw OR LOWER(t.description) LIKE :kw ORDER BY t.id",
                    Ticket.class);
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            return query.list();
        } catch (Exception e) {
            System.err.println("Error searching tickets: " + e.getMessage());
            return List.of();
        }
    }
}
