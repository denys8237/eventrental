package com.eventrental.cli;

import java.util.Scanner;

/** Простий читач текстових значень з консолі. */
public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) { this.scanner = scanner; }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Введіть ціле число."); }
        }
    }
}
