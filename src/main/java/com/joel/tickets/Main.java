package com.joel.tickets;

import com.joel.tickets.application.TicketService;
import com.joel.tickets.console.TicketConsole;
import com.joel.tickets.infrastructure.Database;
import com.joel.tickets.infrastructure.HibernateTicketRepository;
import org.hibernate.SessionFactory;

import java.time.Clock;
import java.util.Scanner;

/** Composition root: connects the console, the use cases and the database. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try (SessionFactory database = Database.connect()) {
            TicketService tickets = new TicketService(new HibernateTicketRepository(database), Clock.systemDefaultZone());
            new TicketConsole(tickets, new Scanner(System.in), System.out).run();
        }
    }
}
