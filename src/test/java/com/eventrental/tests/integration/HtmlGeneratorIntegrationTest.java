package com.eventrental.tests.integration;

import com.eventrental.model.Equipment;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RequestPosition;
import com.eventrental.di.EventRentalModule;
import com.eventrental.di.GuiceRentalRequestFactory;
import com.eventrental.persistence.SQLitePositionStorageService;
import com.eventrental.service.PositionStorageService;
import com.eventrental.tests.support.FakePositionStorageService;
import com.eventrental.web.StaticHtmlGenerator;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.util.Modules;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;

/** Перевіряє SQLite → HTML-потік на ізольованій тестовій БД. */
public class HtmlGeneratorIntegrationTest {
    public static void run() {
        Path database = null;
        try {
            database = Files.createTempFile("eventrental-html-test-", ".db");
            try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.toAbsolutePath())) {
                Connection testConnection = connection;
                Injector injector = Guice.createInjector(Modules.override(new EventRentalModule())
                        .with(new AbstractModule() {
                            @Provides
                            @Singleton
                            Connection provideTestConnection() {
                                return testConnection;
                            }
                        }));
                PositionStorageService storage = injector.getInstance(PositionStorageService.class);
                storage.prepareCurrentDataSet();
                RentalRequest request = new GuiceRentalRequestFactory(injector).create(
                        new Event("HTML", "Студія", LocalDate.now().plusDays(1)));
                if (injector.getInstance(PositionStorageService.class) != storage) {
                    throw new AssertionError("HTML і RentalRequest мають використовувати той самий singleton-сервіс.");
                }
                request.addPosition(new RequestPosition(new Equipment("LIGHT", "Світло", "Освітлення"), 2));
                new StaticHtmlGenerator(storage).generate();

                String html = Files.readString(Path.of("target/eventrental.html"), StandardCharsets.UTF_8);
                for (String required : new String[] {
                        "<th>rental_request_id</th>", "<th>equipment_code</th>",
                        "<th>equipment_name</th>", "<th>requested_quantity</th>",
                        "<th>availability_status</th>", "<td>LIGHT</td>",
                        "<td>Світло</td>", "<td>2</td>", "<td>UNAVAILABLE</td>"
                }) {
                    if (!html.contains(required)) throw new AssertionError("HTML не містить збережене значення: " + required);
                }

                storage.prepareCurrentDataSet();
                new StaticHtmlGenerator(storage).generate();
                String emptyHtml = Files.readString(Path.of("target/eventrental.html"), StandardCharsets.UTF_8);
                if (!emptyHtml.contains("<th>equipment_code</th>") || emptyHtml.contains("<tbody><tr>")) {
                    throw new AssertionError("Для порожньої таблиці мають залишитися лише заголовки.");
                }
            }
            assertReadFailureStopsGeneration();
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            throw new AssertionError("HTML integration test failed: " + e.getMessage(), e);
        } finally {
            try {
                if (database != null) Files.deleteIfExists(database);
            } catch (Exception e) {
                throw new AssertionError("Не вдалося видалити тимчасову HTML test database.", e);
            }
        }
    }

    private static void assertReadFailureStopsGeneration() {
        FakePositionStorageService storage = new FakePositionStorageService();
        storage.failReads("Помилка читання SQLite: integration test");
        try {
            new StaticHtmlGenerator(storage).generate();
            throw new AssertionError("Помилка читання має перервати генерацію HTML.");
        } catch (IllegalStateException expected) {
            if (!expected.getMessage().contains("Помилка читання SQLite: integration test")) {
                throw new AssertionError("Втрачено первинну причину помилки читання.", expected);
            }
        }
    }
}
