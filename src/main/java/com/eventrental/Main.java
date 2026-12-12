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

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;

/** Точка складання та входу навчального консольного застосунку EventRental. */
public class Main {
    public static void main(String[] args) {
        Connection connection = null;
        int exitCode = 0;
        try {
            Files.createDirectories(Path.of("target"));
            Injector injector = Guice.createInjector(new EventRentalModule());
            connection = injector.getInstance(Connection.class);
            PositionStorageService storage = injector.getInstance(PositionStorageService.class);
            GuiceRentalRequestFactory factory = new GuiceRentalRequestFactory(injector);
            StaticHtmlGenerator htmlGenerator = new StaticHtmlGenerator(storage);

            InMemoryRentalRepository repository = new InMemoryRentalRepository();
            DemoData.initialize(repository);
            new DemoApplication(repository, factory, storage, htmlGenerator).run();
        } catch (Exception e) {
            exitCode = reportFailure(e.getMessage());
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception e) {
                    System.out.println("ВІДМОВА: Не вдалося закрити SQLite-з'єднання: " + e.getMessage());
                    exitCode = 1;
                }
            }
        }
        if (exitCode != 0) System.exit(exitCode);
    }

    static int reportFailure(String message) {
        System.out.println(message != null && message.startsWith("ВІДМОВА:")
                ? message
                : "ВІДМОВА: " + (message == null ? "Невідома помилка застосунку." : message));
        return 1;
    }
}
