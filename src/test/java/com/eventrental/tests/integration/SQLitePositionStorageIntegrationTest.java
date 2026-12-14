package com.eventrental.tests.integration;

import com.eventrental.model.Equipment;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RequestPosition;
import com.eventrental.persistence.SQLitePositionStorageService;
import com.eventrental.service.PositionStorageException;
import com.eventrental.service.RequestPositionRow;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/** Перевіряє SQLite-схему, обмеження, ключ і очищення на окремому файлі БД. */
public class SQLitePositionStorageIntegrationTest {
    public static void run() {
        Path database = null;
        try {
            database = Files.createTempFile("eventrental-storage-test-", ".db");
            try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.toAbsolutePath())) {
                SQLitePositionStorageService storage = new SQLitePositionStorageService(connection);
                storage.prepareCurrentDataSet();
                assertSchema(connection);

                RentalRequest first = request(storage, "Перший захід");
                first.addPosition(new RequestPosition(new Equipment("LIGHT", "Світло", "Освітлення"), 2));
                RentalRequest second = request(storage, "Другий захід");
                second.addPosition(new RequestPosition(new Equipment("SPEAK", "Акустика", "Звук"), 1));
                if (storage.readPositions().size() != 2) throw new AssertionError("Мають зберегтися обидві тестові позиції.");

                storage.prepareCurrentDataSet();
                RentalRequest current = request(storage, "Поточний захід");
                List<RequestPositionRow> beforeRows = storage.readPositions();
                current.addPosition(new RequestPosition(new Equipment("LIGHT2", "Світло 2", "Освітлення"), 2));
                List<RequestPositionRow> currentRows = storage.readPositions();
                if (currentRows.size() != beforeRows.size() + 1) {
                    throw new AssertionError("Підготовка набору не має очищувати раніше збережені позиції.");
                }

                try {
                    storage.updatePosition("LIGHT", new RequestPosition(
                            new Equipment("LIGHT", "Оновлене світло", "Освітлення"), 3));
                    if (!storage.readPositions().stream()
                            .anyMatch(row -> "Оновлене світло".equals(row.equipmentName()))) {
                        throw new AssertionError("Виправлення за equipmentCode має змінювати рядок.");
                    }
                    storage.deletePosition("LIGHT");
                    if (storage.readPositions().stream()
                            .anyMatch(row -> "LIGHT".equals(row.equipmentCode()))) {
                        throw new AssertionError("Видалення за equipmentCode має видаляти рядок.");
                    }
                } catch (PositionStorageException expected) {
                    throw new AssertionError("CRUD за equipmentCode не має давати відмову сховища.", expected);
                }

                assertConstraint(connection, 0);
                assertStatusConstraint(connection);
            }
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            throw new AssertionError("SQLite integration test failed: " + e.getMessage(), e);
        } finally {
            try {
                if (database != null) Files.deleteIfExists(database);
            } catch (Exception e) {
                throw new AssertionError("Не вдалося видалити тимчасову SQLite test database.", e);
            }
        }
    }

    private static RentalRequest request(SQLitePositionStorageService storage, String name) {
        return new RentalRequest(new Event(name, "Київ", LocalDate.now().plusDays(1)), storage);
    }

    private static void assertSchema(Connection connection) throws Exception {
        String[][] expected = {
                {"rental_request_id", "TEXT"}, {"equipment_code", "TEXT"},
                {"equipment_name", "TEXT"}, {"requested_quantity", "INTEGER"},
                {"availability_status", "TEXT"}
        };
        try (Statement statement = connection.createStatement();
             ResultSet columns = statement.executeQuery("PRAGMA table_info(request_positions)")) {
            int index = 0;
            while (columns.next()) {
                if (index >= expected.length || !expected[index][0].equals(columns.getString("name"))
                        || !expected[index][1].equalsIgnoreCase(columns.getString("type"))
                        || columns.getInt("notnull") != 1) {
                    throw new AssertionError("Невідповідна схема request_positions.");
                }
                int primaryKeyOrder = columns.getInt("pk");
                if (index < 2 && primaryKeyOrder != index + 1 || index >= 2 && primaryKeyOrder != 0) {
                    throw new AssertionError("Невідповідний складений первинний ключ.");
                }
                index++;
            }
            if (index != expected.length) throw new AssertionError("Таблиця має містити рівно п'ять стовпців.");
        }
    }

    private static void assertConstraint(Connection connection, int invalidQuantity) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO request_positions VALUES ('bad', 'INVALID', 'Invalid', ?, 'UNAVAILABLE')")) {
            statement.setInt(1, invalidQuantity);
            try {
                statement.executeUpdate();
                throw new AssertionError("Обмеження кількості має відхилити нуль.");
            } catch (java.sql.SQLException expected) {
                if (expected.getMessage() == null) throw new AssertionError("Відмова БД має мати причину.");
            }
        }
    }

    private static void assertStatusConstraint(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement()) {
            try {
                statement.executeUpdate("INSERT INTO request_positions VALUES "
                        + "('bad-status', 'INVALID', 'Invalid', 1, 'UNKNOWN')");
                throw new AssertionError("Обмеження статусу має відхилити невідоме значення.");
            } catch (java.sql.SQLException expected) {
                if (expected.getMessage() == null) throw new AssertionError("Відмова БД має мати причину.");
            }
        }
    }
}
