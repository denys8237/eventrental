package com.eventrental.tests.integration;

import com.eventrental.di.EventRentalModule;
import com.eventrental.di.GuiceRentalRequestFactory;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.persistence.SQLitePositionStorageService;
import com.eventrental.service.PositionStorageService;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.util.Modules;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;

/** Перевіряє ланцюжок фабрики та singleton-залежностей Guice на ізольованій БД. */
public class GuiceFactoryIntegrationTest {
    public static void run() {
        Path database = null;
        Connection connection = null;
        try {
            database = Files.createTempFile("eventrental-guice-test-", ".db");
            connection = DriverManager.getConnection("jdbc:sqlite:" + database.toAbsolutePath());
            Connection testConnection = connection;
            Injector injector = Guice.createInjector(Modules.override(new EventRentalModule())
                    .with(new AbstractModule() {
                        @Provides
                        @Singleton
                        Connection provideTestConnection() {
                            return testConnection;
                        }
                    }));
            GuiceRentalRequestFactory factory = new GuiceRentalRequestFactory(injector);
            RentalRequest request = factory.create(new Event("Guice", "Студія",
                    LocalDate.now().plusDays(1)));
            if (request == null) throw new AssertionError("Guice не створив RentalRequest.");
            PositionStorageService first = injector.getInstance(PositionStorageService.class);
            PositionStorageService second = injector.getInstance(PositionStorageService.class);
            Connection connectionFirst = injector.getInstance(Connection.class);
            Connection connectionSecond = injector.getInstance(Connection.class);
            if (!(first instanceof SQLitePositionStorageService)) {
                throw new AssertionError("Модуль має прив'язувати SQLitePositionStorageService.");
            }
            if (first != second) throw new AssertionError("PositionStorageService не є singleton.");
            if (connectionFirst != connectionSecond || connectionFirst != connection) {
                throw new AssertionError("Connection має бути спільним singleton.");
            }
            try {
                factory.create(new Event("Минуле", "Студія", LocalDate.now()));
                throw new AssertionError("Помилка доменної валідації має бути передана без обгортки Guice.");
            } catch (IllegalArgumentException expected) {
                if (!"Дата заходу має бути пізніше за сьогоднішню дату.".equals(expected.getMessage())) {
                    throw new AssertionError("Змінено повідомлення доменної валідації.", expected);
                }
            }
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            throw new AssertionError("Guice integration test failed: " + e.getMessage(), e);
        } finally {
            try {
                if (connection != null && !connection.isClosed()) connection.close();
                if (database != null) Files.deleteIfExists(database);
            } catch (Exception e) {
                throw new AssertionError("Не вдалося закрити тестову БД.", e);
            }
        }
    }
}
