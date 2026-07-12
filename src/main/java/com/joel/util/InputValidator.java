package com.joel.util;

import com.joel.entity.TicketCategory;
import com.joel.entity.TicketPriority;
import com.joel.entity.TicketStatus;

import java.util.Scanner;

public class InputValidator {

    public static String readNonEmptyString(Scanner scanner, String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public static Long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public static TicketCategory readCategory(Scanner scanner) {
        while (true) {
            System.out.print("Category " + enumOptions(TicketCategory.values()) + ": ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return TicketCategory.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid category. Please try again.");
            }
        }
    }

    public static TicketPriority readPriority(Scanner scanner) {
        while (true) {
            System.out.print("Priority " + enumOptions(TicketPriority.values()) + ": ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return TicketPriority.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid priority. Please try again.");
            }
        }
    }

    public static TicketStatus readStatus(Scanner scanner) {
        while (true) {
            System.out.print("Status " + enumOptions(TicketStatus.values()) + ": ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return TicketStatus.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid status. Please try again.");
            }
        }
    }

    private static String enumOptions(Object[] values) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < values.length; i++) {
            sb.append(values[i]);
            if (i < values.length - 1) sb.append("/");
        }
        sb.append(")");
        return sb.toString();
    }
}
