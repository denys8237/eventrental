package com.eventrental;

import com.eventrental.demo.DemoApplication;
import com.eventrental.demo.DemoData;
import com.eventrental.di.EventRentalModule;
import com.eventrental.di.GuiceRentalRequestFactory;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.PositionStorageService;
import com.eventrental.web.StaticHtmlGenerator;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.ProvisionException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;

/** Точка складання та входу навчального консольного застосунку EventRental. */
public class Main {
    public static void main(String[] args) {
        Connection connection = null;
        int exitCode = 0;
        boolean runCompleted = false;
        try {
            Files.createDirectories(Path.of("target"));
            Injector injector = Guice.createInjector(new EventRentalModule());
            connection = injector.getInstance(Connection.class);
            PositionStorageService storage = injector.getInstance(PositionStorageService.class);
            GuiceRentalRequestFactory factory = new GuiceRentalRequestFactory(injector);
            StaticHtmlGenerator htmlGenerator = new StaticHtmlGenerator(storage);

            InMemoryRentalRepository repository = new InMemoryRentalRepository();
            DemoData.initialize(repository);
            boolean demoCompleted = new DemoApplication(repository, factory, storage, htmlGenerator).run();
            runCompleted = demoCompleted;
            if (!demoCompleted) exitCode = 1;
        } catch (ProvisionException e) {
            exitCode = reportDatabaseOpenFailure(e);
        } catch (Exception e) {
            exitCode = reportFailure(e.getMessage());
        } finally {
            exitCode = closeConnection(connection, runCompleted && exitCode == 0, exitCode);
        }
        if (exitCode != 0) System.exit(exitCode);
    }

    static int closeConnection(Connection connection, boolean reportSuccess, int exitCode) {
        if (connection == null) return exitCode;
        try {
            connection.close();
        } catch (Exception e) {
            return reportFailure("ВІДМОВА: Не вдалося закрити SQLite-з'єднання: " + e.getMessage());
        }
        if (reportSuccess) {
            System.out.println("УСПІХ: Дані збережено у target/eventrental.db");
            System.out.println("УСПІХ: Вебсторінку створено: target/eventrental.html");
        }
        return exitCode;
    }

    static int reportDatabaseOpenFailure(ProvisionException exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String reason = cause.getMessage();
        if (reason == null || reason.isBlank()) reason = cause.getClass().getSimpleName();
        reason = reason.replaceAll("\\R+", " ").trim();
        return reportFailure("ВІДМОВА: Не вдалося відкрити SQLite: " + reason);
    }

    static int reportFailure(String message) {
        System.out.println(message != null && message.startsWith("ВІДМОВА:")
                ? message
                : "ВІДМОВА: " + (message == null ? "Невідома помилка застосунку." : message));
        return 1;
    }
}
