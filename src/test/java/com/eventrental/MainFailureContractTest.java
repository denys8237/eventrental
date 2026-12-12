package com.eventrental;

import com.google.inject.ProvisionException;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;

/** Перевіряє одноразовий формат відмови та ненульовий код завершення. */
public class MainFailureContractTest {
    public static void run() {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            exitCode = Main.reportFailure("ВІДМОВА: Не вдалося зберегти позицію заявки: причина");
        } finally {
            System.setOut(original);
        }
        String text = output.toString(StandardCharsets.UTF_8);
        if (exitCode != 1 || text.lines().count() != 1
                || !text.startsWith("ВІДМОВА: Не вдалося зберегти позицію заявки: причина")) {
            throw new AssertionError("Помилка має друкуватися один раз і завершуватися кодом 1.");
        }
        assertCloseFailureSuppressesSuccess();
        assertSuccessfulClosePrintsFinalLinesInOrder();
        assertFailureCodeSurvivesSuccessfulClose();
        assertFailureCodeSurvivesNullConnection();
    }

    public static void assertDatabaseOpenProvisionFailureIsSimplified() {
        ProvisionException failure = new ProvisionException("Guice provisioning failed");
        failure.initCause(new SQLException("database locked\r\nadditional details"));
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            exitCode = Main.reportDatabaseOpenFailure(failure);
        } finally {
            System.setOut(original);
        }
        String text = output.toString(StandardCharsets.UTF_8);
        if (exitCode != 1 || text.lines().count() != 1
                || !text.equals("ВІДМОВА: Не вдалося відкрити SQLite: database locked additional details"
                + System.lineSeparator())) {
            throw new AssertionError("ProvisionException має друкувати причину відкриття SQLite одним коротким рядком.");
        }
    }

    private static void assertCloseFailureSuppressesSuccess() {
        AtomicBoolean closed = new AtomicBoolean();
        Connection connection = connection(closed, true);
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            exitCode = Main.closeConnection(connection, true, 0);
        } finally {
            System.setOut(original);
        }
        String text = output.toString(StandardCharsets.UTF_8);
        if (!closed.get() || exitCode != 1 || text.lines().count() != 1
                || !text.startsWith("ВІДМОВА: Не вдалося закрити SQLite-з'єднання: simulated close failure")
                || text.contains("УСПІХ:")) {
            throw new AssertionError("Невдале закриття SQLite не має друкувати успішні рядки.");
        }
    }

    private static void assertSuccessfulClosePrintsFinalLinesInOrder() {
        AtomicBoolean closed = new AtomicBoolean();
        Connection connection = connection(closed, false);
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            exitCode = Main.closeConnection(connection, true, 0);
        } finally {
            System.setOut(original);
        }
        String expected = "УСПІХ: Дані збережено у target/eventrental.db"
                + System.lineSeparator()
                + "УСПІХ: Вебсторінку створено: target/eventrental.html"
                + System.lineSeparator();
        if (!closed.get() || exitCode != 0 || !expected.equals(output.toString(StandardCharsets.UTF_8))) {
            throw new AssertionError("Після успішного закриття має зберігатися порядок фінальних рядків.");
        }
    }

    private static void assertFailureCodeSurvivesSuccessfulClose() {
        AtomicBoolean closed = new AtomicBoolean();
        int exitCode = Main.closeConnection(connection(closed, false), false, 1);
        if (!closed.get() || exitCode != 1) {
            throw new AssertionError("Успішне закриття не має скидати код завершення після помилки.");
        }
    }

    private static void assertFailureCodeSurvivesNullConnection() {
        int exitCode = Main.closeConnection(null, false, 1);
        if (exitCode != 1) {
            throw new AssertionError("Відсутнє з'єднання не має скидати код завершення після помилки.");
        }
    }

    private static Connection connection(AtomicBoolean closed, boolean failOnClose) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class}, (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        closed.set(true);
                        if (failOnClose) throw new SQLException("simulated close failure");
                        return null;
                    }
                    return null;
                });
    }
}
