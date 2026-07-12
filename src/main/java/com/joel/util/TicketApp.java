package com.joel.util;

import com.joel.dao.TicketDao;
import com.joel.entity.Ticket;

import java.util.List;
import java.util.Scanner;

public class TicketApp {

    private static final TicketDao ticketDao = new TicketDao();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("=== Ticket Management System ===");

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> createTicket();
                case "2" -> viewAllTickets();
                case "3" -> viewSingleTicket();
                case "4" -> updateTicket();
                case "5" -> deleteTicket();
                case "6" -> searchTickets();
                case "0" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid option. Please choose 0-6.");
            }
        }

        HibernateUtil.shutdown();
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1. Create Ticket");
        System.out.println("2. View All Tickets");
        System.out.println("3. View Single Ticket");
        System.out.println("4. Update Ticket");
        System.out.println("5. Delete Ticket");
        System.out.println("6. Search Tickets");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void createTicket() {
        System.out.println("\n-- Create Ticket --");
        String title = InputValidator.readNonEmptyString(scanner, "Title: ");
        String description = InputValidator.readNonEmptyString(scanner, "Description: ");
        var category = InputValidator.readCategory(scanner);
        var priority = InputValidator.readPriority(scanner);
        var status = InputValidator.readStatus(scanner);

        Ticket ticket = new Ticket(title, description, category, priority, status);
        Ticket saved = ticketDao.create(ticket);

        if (saved != null) {
            System.out.println("Ticket created with ID: " + saved.getId());
        } else {
            System.out.println("Failed to create ticket.");
        }
    }

    private static void viewAllTickets() {
        System.out.println("\n-- All Tickets --");
        List<Ticket> tickets = ticketDao.getAll();
        if (tickets.isEmpty()) {
            System.out.println("No tickets found.");
            return;
        }
        tickets.forEach(System.out::println);
    }

    private static void viewSingleTicket() {
        System.out.println("\n-- View Single Ticket --");
        Long id = InputValidator.readLong(scanner, "Enter ticket ID: ");
        Ticket ticket = ticketDao.getById(id);
        if (ticket == null) {
            System.out.println("No ticket found with ID " + id);
        } else {
            System.out.println(ticket);
        }
    }

    private static void updateTicket() {
        System.out.println("\n-- Update Ticket --");
        Long id = InputValidator.readLong(scanner, "Enter ticket ID to update: ");
        Ticket ticket = ticketDao.getById(id);

        if (ticket == null) {
            System.out.println("No ticket found with ID " + id);
            return;
        }

        System.out.println("Current: " + ticket);
        System.out.println("Enter new values:");

        ticket.setName(InputValidator.readNonEmptyString(scanner, "Name: "));
        ticket.setDescription(InputValidator.readNonEmptyString(scanner, "Description: "));
        ticket.setCategory(InputValidator.readCategory(scanner));
        ticket.setPriority(InputValidator.readPriority(scanner));
        ticket.setStatus(InputValidator.readStatus(scanner));

        boolean success = ticketDao.update(ticket);
        System.out.println(success ? "Ticket updated." : "Failed to update ticket.");
    }

    private static void deleteTicket() {
        System.out.println("\n-- Delete Ticket --");
        Long id = InputValidator.readLong(scanner, "Enter ticket ID to delete: ");
        boolean success = ticketDao.delete(id);
        System.out.println(success ? "Ticket deleted." : "No ticket found with that ID.");
    }

    private static void searchTickets() {
        System.out.println("\n-- Search Tickets --");
        String keyword = InputValidator.readNonEmptyString(scanner, "Enter keyword (title/description): ");
        List<Ticket> results = ticketDao.search(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching tickets found.");
            return;
        }
        results.forEach(System.out::println);
    }
}
