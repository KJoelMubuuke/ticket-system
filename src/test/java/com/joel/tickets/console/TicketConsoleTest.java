package com.joel.tickets.console;

import com.joel.tickets.application.TicketService;
import com.joel.tickets.infrastructure.HibernateTicketRepository;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Clock;
import java.util.Scanner;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Types into the real console, backed by an in-memory database. */
class TicketConsoleTest {

    private static final String CREATE = "1\nNo internet\nRouter is down\ntechnical\nhigh\n";

    private SessionFactory database;

    @BeforeEach
    void startDatabase() {
        database = new Configuration().configure()
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1")
                .setProperty("hibernate.connection.username", "sa")
                .buildSessionFactory();
    }

    @AfterEach
    void stopDatabase() {
        database.close();
    }

    private String type(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new TicketConsole(new TicketService(new HibernateTicketRepository(database), Clock.systemDefaultZone()),
                new Scanner(input), new PrintStream(output)).run();
        return output.toString();
    }

    @Test
    @DisplayName("a created ticket can be found again")
    void createAndView() {
        assertTrue(type(CREATE + "0\n").contains("Created: #1 No internet [OPEN, HIGH, TECHNICAL]"));
        assertTrue(type("3\n1\n0\n").contains("Found: #1 No internet"));
    }

    @Test
    @DisplayName("edits and status changes are saved")
    void editAndMove() {
        type(CREATE + "4\n1\nSlow internet\nSince Monday\nbilling\nlow\n5\n1\nin progress\n0\n");

        assertTrue(type("2\n0\n").contains("#1 Slow internet [IN_PROGRESS, LOW, BILLING]"));
    }

    @Test
    @DisplayName("search ignores case and treats % as an ordinary character")
    void search() {
        type(CREATE);

        assertTrue(type("7\nROUTER\n0\n").contains("#1 No internet"));
        assertTrue(type("7\n%\n0\n").contains("No tickets found."));
    }

    @Test
    @DisplayName("a deleted ticket is gone")
    void delete() {
        assertTrue(type(CREATE + "6\n1\n3\n1\n0\n").contains("There is no ticket with ID 1"));
    }

    @Test
    @DisplayName("bad input is explained and asked for again")
    void badInput() {
        String output = type("9\n3\nabc\n1\n5\n1\nlost\nclosed\n0\n");

        assertTrue(output.contains("Please choose 0 to 7."));
        assertTrue(output.contains("Please enter a whole number."));
        assertTrue(output.contains("Please choose one of OPEN/IN_PROGRESS/RESOLVED/CLOSED."));
        assertTrue(output.endsWith("Goodbye!" + System.lineSeparator()));
    }
}
