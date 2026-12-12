package com.eventrental.persistence;

import com.eventrental.model.RentalRequest;
import com.eventrental.model.RequestPosition;
import com.eventrental.service.PositionStorageService;
import com.eventrental.service.PositionStorageException;
import com.eventrental.service.RequestPositionRow;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC-сервіс для єдиного SQLite-зв'язку позиції заявки. */
@Singleton
public class SQLitePositionStorageService implements PositionStorageService {
    private final Connection connection;

    @Inject
    public SQLitePositionStorageService(Connection connection) {
        if (connection == null) throw new IllegalArgumentException("З'єднання SQLite обов'язкове.");
        this.connection = connection;
    }

    @Override
    public void prepareCurrentDataSet() {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS request_positions (" +
                    "rental_request_id TEXT NOT NULL, " +
                    "equipment_code TEXT NOT NULL, " +
                    "equipment_name TEXT NOT NULL, " +
                    "requested_quantity INTEGER NOT NULL, " +
                    "availability_status TEXT NOT NULL, " +
                    "PRIMARY KEY (rental_request_id, equipment_code), " +
                    "CHECK (length(equipment_code) > 0), " +
                    "CHECK (length(equipment_name) > 0), " +
                    "CHECK (requested_quantity > 0), " +
                    "CHECK (availability_status IN ('AVAILABLE','PARTIALLY_AVAILABLE','UNAVAILABLE'))" +
                    ")");
            statement.executeUpdate("DELETE FROM request_positions");
        } catch (SQLException e) {
            throw new RuntimeException("Помилка підготовки SQLite: " + e.getMessage(), e);
        }
    }

    @Override
    public void savePosition(RentalRequest request, RequestPosition position) {
        String sql = "INSERT INTO request_positions " +
                "(rental_request_id,equipment_code,equipment_name,requested_quantity,availability_status) " +
                "VALUES (?,?,?,?,?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.getId().toString());
            statement.setString(2, position.getEquipment().getId());
            statement.setString(3, position.getEquipment().getName());
            statement.setInt(4, position.getRequestedQuantity());
            statement.setString(5, position.getAvailabilityStatus().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PositionStorageException(e.getMessage(), e);
        }
    }

    @Override
    public List<RequestPositionRow> readPositions() {
        String sql = "SELECT rental_request_id,equipment_code,equipment_name,requested_quantity,availability_status " +
                "FROM request_positions ORDER BY rental_request_id,equipment_code";
        List<RequestPositionRow> rows = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                rows.add(new RequestPositionRow(
                        result.getString("rental_request_id"),
                        result.getString("equipment_code"),
                        result.getString("equipment_name"),
                        result.getInt("requested_quantity"),
                        result.getString("availability_status")));
            }
            return rows;
        } catch (SQLException e) {
            throw new RuntimeException("Помилка читання SQLite: " + e.getMessage(), e);
        }
    }
}
