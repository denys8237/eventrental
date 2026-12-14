package com.eventrental.tests.integration;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestResult;
import com.eventrental.model.RequestPosition;
import com.eventrental.persistence.SQLitePositionStorageService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/** Перевіряє атомарний R4 і запис під паралельними створеннями. */
public class RentalRequestConcurrencyTest {
    public static void run() throws Exception {
        Path database = Files.createTempFile("eventrental-concurrency-test-", ".db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.toAbsolutePath())) {
            SQLitePositionStorageService storage = new SQLitePositionStorageService(connection);
            storage.prepareCurrentDataSet();
            RentalRequest request = new RentalRequest(
                    new Event("Конкурентний захід", "Київ", LocalDate.now().plusDays(1)), storage);
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(2);
            AtomicReference<RentalRequestResult> first = new AtomicReference<>();
            AtomicReference<RentalRequestResult> second = new AtomicReference<>();

            Thread a = attempt(start, done, first, request, "Світло");
            Thread b = attempt(start, done, second, request, "Інше світло");
            a.start();
            b.start();
            start.countDown();
            done.await();

            int successCount = 0;
            if (first.get() != null
                    && first.get().getKind() == RentalRequestResult.Kind.POSITION_ADDED) successCount++;
            if (second.get() != null
                    && second.get().getKind() == RentalRequestResult.Kind.POSITION_ADDED) successCount++;
            if (successCount != 1 || storage.readPositions().size() != 1
                    || request.getPositions().size() != 1) {
                throw new AssertionError("Паралельний R4 має дозволити лише один запис у SQLite.");
            }
        } finally {
            Files.deleteIfExists(database);
        }
        System.out.println("RentalRequestConcurrencyTest: успішно.");
    }

    private static Thread attempt(CountDownLatch start, CountDownLatch done,
                                  AtomicReference<RentalRequestResult> result,
                                  RentalRequest request, String name) {
        return new Thread(() -> {
            try {
                start.await();
                result.set(request.addRequestPosition(
                        RequestPosition.fromRequestValues("LIGHT", name, 2, "AVAILABLE")));
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(exception);
            } finally {
                done.countDown();
            }
        });
    }
}
