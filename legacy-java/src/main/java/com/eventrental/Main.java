package com.eventrental;

import com.eventrental.controller.EventRentalController;
import com.eventrental.di.EventRentalModule;
import com.eventrental.di.GuiceRentalRequestFactory;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestResult;
import com.eventrental.service.PositionStorageService;
import com.eventrental.web.EventRentalWebServer;
import com.eventrental.view.EventRentalWebView;
import com.google.inject.Guice;
import com.google.inject.Injector;

import java.net.BindException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicBoolean;

/** Точка складання та входу локального вебзастосунку EventRental. */
public class Main {
    public static void main(String[] args) {
        Connection connection = null;
        EventRentalWebServer server = null;
        Thread shutdownHook = null;
        AtomicBoolean resourcesClosed = new AtomicBoolean();
        try {
            Files.createDirectories(Path.of("target"));
            Injector injector = Guice.createInjector(new EventRentalModule());
            connection = injector.getInstance(Connection.class);
            PositionStorageService storage = injector.getInstance(PositionStorageService.class);
            storage.prepareCurrentDataSet();
            server = injector.getInstance(EventRentalWebServer.class);

            Connection shutdownConnection = connection;
            EventRentalWebServer shutdownServer = server;
            shutdownHook = new Thread(() -> stopAndClose(
                    shutdownServer, shutdownConnection, resourcesClosed), "eventrental-shutdown");
            Runtime.getRuntime().addShutdownHook(shutdownHook);

            Event event = new Event("Корпоративна конференція", "Київ",
                    LocalDate.now().plusDays(30));
            RentalRequest request = new GuiceRentalRequestFactory(injector).create(event);
            ensureLoaded(request.readPositions());
            EventRentalWebView view = new EventRentalWebView();
            EventRentalController controller = new EventRentalController(request, view);
            server.start(controller, 8080);
            ensureLoaded(request.readPositions());
            System.out.println("Вебсервер запущено: http://localhost:8080/");
        } catch (Exception exception) {
            reportFailure(failureMessage(exception));
            stopAndClose(server, connection, resourcesClosed);
            if (shutdownHook != null) {
                try {
                    Runtime.getRuntime().removeShutdownHook(shutdownHook);
                } catch (IllegalStateException ignored) {
                    // Shutdown is already in progress; the registered hook owns cleanup.
                }
            }
            System.exit(1);
        }
    }

    static int reportFailure(String message) {
        System.out.println("ВІДМОВА: " + message);
        return 1;
    }

    static String failureMessage(Throwable failure) {
        if (hasCause(failure, BindException.class)) return "Порт 8080 зайнятий.";
        if (hasCause(failure, SQLException.class)) return "Не вдалося відкрити або підготувати базу даних SQLite.";
        return "Не вдалося запустити вебсервер.";
    }

    private static void ensureLoaded(RentalRequestResult result) {
        if (result.getKind() != RentalRequestResult.Kind.READ_SUCCESS) {
            throw new IllegalStateException("Не вдалося завантажити позиції зі сховища.");
        }
    }

    private static boolean hasCause(Throwable failure, Class<? extends Throwable> type) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (type.isInstance(cause)) return true;
        }
        return false;
    }

    private static void stopAndClose(EventRentalWebServer server, Connection connection,
                                     AtomicBoolean resourcesClosed) {
        if (!resourcesClosed.compareAndSet(false, true)) return;
        if (server != null) {
            try {
                server.stop();
            } catch (RuntimeException exception) {
                System.out.println("ВІДМОВА: Не вдалося зупинити вебсервер.");
            }
        }
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException exception) {
                System.out.println("ВІДМОВА: Не вдалося закрити SQLite-з'єднання.");
            }
        }
    }
}
