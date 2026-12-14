package com.eventrental;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.BindException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/** Перевіряє українські повідомлення помилок запуску й код завершення. */
public class MainFailureContractTest {
    public static void run() {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            exitCode = Main.reportFailure("Порт 8080 зайнятий.");
        } finally {
            System.setOut(original);
        }
        String text = output.toString(StandardCharsets.UTF_8);
        if (exitCode != 1 || !text.equals("ВІДМОВА: Порт 8080 зайнятий." + System.lineSeparator())) {
            throw new AssertionError("Відмова запуску має друкуватися один раз з кодом 1.");
        }
        if (!"Порт 8080 зайнятий.".equals(Main.failureMessage(
                new RuntimeException("generic bind error", new BindException("Address already in use"))))) {
            throw new AssertionError("Зайнятий порт треба визначати за типом винятку.");
        }
        if (!"Не вдалося відкрити або підготувати базу даних SQLite.".equals(
                Main.failureMessage(new RuntimeException("db", new SQLException("database unavailable"))))) {
            throw new AssertionError("Помилка відкриття SQLite має мати зрозуміле повідомлення.");
        }
        if (!"Не вдалося запустити вебсервер.".equals(
                Main.failureMessage(new IllegalStateException("some unexpected problem")))) {
            throw new AssertionError("Невідома помилка запуску має отримати українське повідомлення.");
        }
    }
}
