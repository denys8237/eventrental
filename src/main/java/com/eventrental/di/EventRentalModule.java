package com.eventrental.di;

import com.eventrental.persistence.SQLitePositionStorageService;
import com.eventrental.service.PositionStorageService;
import com.eventrental.web.EventRentalWebServer;
import com.eventrental.web.JavalinEventRentalWebServer;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Composition root для єдиного SQLite-сервісу й одного з'єднання. */
public class EventRentalModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(PositionStorageService.class).to(SQLitePositionStorageService.class).in(Singleton.class);
        bind(EventRentalWebServer.class).to(JavalinEventRentalWebServer.class).in(Singleton.class);
    }

    @Provides
    @Singleton
    Connection provideConnection() {
        try {
            return DriverManager.getConnection("jdbc:sqlite:target/eventrental.db");
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося відкрити базу даних SQLite.", e);
        }
    }
}
