package com.joel.tickets.console;

import com.joel.tickets.application.TicketService;
import com.joel.tickets.domain.DomainException;
import com.joel.tickets.domain.Ticket;
import com.joel.tickets.domain.TicketCategory;
import com.joel.tickets.domain.TicketPriority;
import com.joel.tickets.domain.TicketStatus;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/** The menu an agent works with. */
public class TicketConsole {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final String MENU = """

            1. Create ticket
            2. View all tickets
            3. View one ticket
            4. Edit ticket
            5. Change status
            6. Delete ticket
            7. Search tickets
            0. Exit
            Choose an option:\s""";

    private final TicketService tickets;
    private final Scanner input;
    private final PrintStream output;
    private final Prompt prompt;

    public TicketConsole(TicketService tickets, Scanner input, PrintStream output) {
        this.tickets = tickets;
        this.input = input;
        this.output = output;
        this.prompt = new Prompt(input, output);
    }

    public void run() {
        output.println("=== Ticket Management System ===");
        output.print(MENU);
        while (input.hasNextLine()) {
            String choice = input.nextLine().trim();
            if (choice.equals("0")) {
                output.println("Goodbye!");
                return;
            }
            try {
                handle(choice);
            } catch (DomainException e) {
                output.println(e.getMessage());
            }
            output.print(MENU);
        }
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> show("Created", tickets.open(prompt.text("Title"), prompt.text("Description"),
                    prompt.choice("Category", TicketCategory.class), prompt.choice("Priority", TicketPriority.class)));
            case "2" -> list(tickets.all());
            case "3" -> show("Found", tickets.find(prompt.number("Ticket ID")));
            case "4" -> edit();
            case "5" -> show("Updated", tickets.moveTo(prompt.number("Ticket ID"),
                    prompt.choice("New status", TicketStatus.class)));
            case "6" -> {
                tickets.delete(prompt.number("Ticket ID"));
                output.println("Ticket deleted.");
            }
            case "7" -> list(tickets.search(prompt.text("Keyword")));
            default -> output.println("Please choose 0 to 7.");
        }
    }

    private void edit() {
        long id = prompt.number("Ticket ID");
        show("Current", tickets.find(id));
        show("Updated", tickets.edit(id, prompt.text("Title"), prompt.text("Description"),
                prompt.choice("Category", TicketCategory.class), prompt.choice("Priority", TicketPriority.class)));
    }

    private void list(List<Ticket> found) {
        if (found.isEmpty()) {
            output.println("No tickets found.");
        }
        found.forEach(ticket -> output.println(format(ticket)));
    }

    private void show(String label, Ticket ticket) {
        output.println(label + ": " + format(ticket));
    }

    private static String format(Ticket ticket) {
        return "#%d %s [%s, %s, %s] %s%n   %s".formatted(ticket.getId(), ticket.getTitle(), ticket.getStatus(),
                ticket.getPriority(), ticket.getCategory(), ticket.getCreatedDate().format(DATE),
                ticket.getDescription());
    }
}
