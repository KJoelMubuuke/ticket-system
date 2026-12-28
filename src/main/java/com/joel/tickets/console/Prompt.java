package com.joel.tickets.console;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Collectors;

/** Asks a question until the answer is usable. */
class Prompt {

    private final Scanner input;
    private final PrintStream output;

    Prompt(Scanner input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    String text(String question) {
        while (true) {
            output.print(question + ": ");
            String answer = input.nextLine().trim();
            if (!answer.isEmpty()) {
                return answer;
            }
            output.println("Please type something.");
        }
    }

    long number(String question) {
        while (true) {
            try {
                return Long.parseLong(text(question));
            } catch (NumberFormatException e) {
                output.println("Please enter a whole number.");
            }
        }
    }

    <E extends Enum<E>> E choice(String question, Class<E> type) {
        String options = Arrays.stream(type.getEnumConstants()).map(Enum::name).collect(Collectors.joining("/"));
        while (true) {
            String answer = text(question + " (" + options + ")").toUpperCase().replace(' ', '_');
            try {
                return Enum.valueOf(type, answer);
            } catch (IllegalArgumentException e) {
                output.println("Please choose one of " + options + ".");
            }
        }
    }
}
