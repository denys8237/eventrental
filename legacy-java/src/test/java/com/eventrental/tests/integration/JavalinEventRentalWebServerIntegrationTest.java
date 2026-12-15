package com.eventrental.tests.integration;

import com.eventrental.controller.EventRentalController;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestResult;
import com.eventrental.model.RentalRequestStatus;
import com.eventrental.persistence.SQLitePositionStorageService;
import com.eventrental.service.PositionStorageService;
import com.eventrental.tests.support.FakePositionStorageService;
import com.eventrental.view.EventRentalWebView;
import com.eventrental.web.JavalinEventRentalWebServer;

import java.net.ServerSocket;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;

/** Перевіряє HTTP-статуси, JSON, коди шляху та помилки на ізольованій SQLite-БД. */
public class JavalinEventRentalWebServerIntegrationTest {
    public static void run() throws Exception {
        Path database = Files.createTempFile("eventrental-http-test-", ".db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.toAbsolutePath())) {
            PositionStorageService storage = new SQLitePositionStorageService(connection);
            storage.prepareCurrentDataSet();
            RentalRequest request = new RentalRequest(
                    new Event("HTTP захід", "Київ", LocalDate.now().plusDays(1)), storage);
            EventRentalWebView view = new EventRentalWebView();
            EventRentalController controller = new EventRentalController(request, view);
            JavalinEventRentalWebServer server = new JavalinEventRentalWebServer();
            int port = availablePort();
            server.start(controller, port);
            HttpClient client = HttpClient.newHttpClient();
            String base = "http://localhost:" + port + "/api/EventRental";
            try {
                assertStatus(send(client, "GET", base, null), 200, "GET");

                String code = "Світло / звук";
                String encodedCode = URLEncoder.encode(code, StandardCharsets.UTF_8)
                        .replace("+", "%20");
                String itemUrl = base + "/" + encodedCode;
                HttpResponse<String> added = send(client, "POST", base,
                        "{\"equipmentCode\":\"Світло / звук\",\"equipmentName\":\"Світло\","
                                + "\"requestedQuantity\":2,\"availabilityStatus\":\"AVAILABLE\"}");
                assertStatus(added, 201, "POST");
                HttpResponse<String> afterAdd = send(client, "GET", base, null);
                assertStatus(afterAdd, 200, "GET після додавання");
                if (!afterAdd.body().contains("Світло / звук")) {
                    throw new AssertionError("Список має показувати додану позицію.");
                }
                assertStatus(send(client, "POST", base,
                        "{\"equipmentCode\":\"Світло / звук\",\"equipmentName\":\"Інша назва\","
                                + "\"requestedQuantity\":1,\"availabilityStatus\":\"AVAILABLE\"}"), 400, "R4");
                assertStatus(send(client, "POST", base,
                        "{\"equipmentCode\":\"BIG\",\"equipmentName\":\"Велике\","
                                + "\"requestedQuantity\":4294967297,\"availabilityStatus\":\"AVAILABLE\"}"),
                        400, "велика кількість");
                assertStatus(send(client, "POST", base,
                        "{\"equipmentCode\":\"STRING\",\"equipmentName\":\"Рядок\","
                                + "\"requestedQuantity\":\"5\",\"availabilityStatus\":\"AVAILABLE\"}"),
                        400, "рядкова кількість");
                assertStatus(send(client, "POST", base, "{"), 400, "malformed JSON");
                assertStatus(send(client, "POST", base, "[]"), 400, "JSON не-об'єкт");
                assertStatus(send(client, "POST", base, ""), 400, "відсутній JSON");
                assertUnchanged(request, storage, 1, code);

                HttpResponse<String> updated = send(client, "PUT", itemUrl,
                        "{\"equipmentName\":\"Оновлене світло\",\"requestedQuantity\":3,"
                                + "\"availabilityStatus\":\"PARTIALLY_AVAILABLE\"}");
                assertStatus(updated, 200, "PUT без коду тіла");
                if (!storage.readPositions().get(0).equipmentName().equals("Оновлене світло")) {
                    throw new AssertionError("PUT має змінити дані в SQLite.");
                }
                assertStatus(send(client, "PUT", itemUrl,
                        "{\"equipmentCode\":\"OTHER\",\"equipmentName\":\"Підміна\","
                                + "\"requestedQuantity\":1,\"availabilityStatus\":\"AVAILABLE\"}"),
                        400, "R5");
                if (!"Оновлене світло".equals(storage.readPositions().get(0).equipmentName())
                        || storage.readPositions().get(0).requestedQuantity() != 3) {
                    throw new AssertionError("Відмова R5 не має змінювати збережену позицію.");
                }
                assertStatus(send(client, "PUT", base + "/missing",
                        "{\"equipmentName\":\"Немає\",\"requestedQuantity\":1,"
                                + "\"availabilityStatus\":\"AVAILABLE\"}"), 404, "PUT відсутнього коду");
                assertStatus(send(client, "DELETE", base + "/missing", null), 404, "DELETE відсутнього коду");
                assertStatus(send(client, "DELETE", itemUrl, null), 200, "DELETE");
                if (!storage.readPositions().isEmpty() || !request.getPositions().isEmpty()) {
                    throw new AssertionError("DELETE має прибрати рядок і об'єкт із колекції.");
                }

                request.setStatus(RentalRequestStatus.COMPLETED);
                assertStatus(send(client, "POST", base,
                        "{\"equipmentCode\":\"LOCK\",\"equipmentName\":\"Заблоковано\","
                                + "\"requestedQuantity\":1,\"availabilityStatus\":\"AVAILABLE\"}"),
                        409, "R6 POST");
                assertStatus(send(client, "PUT", base + "/missing",
                        "{\"equipmentName\":\"Не знайдено\",\"requestedQuantity\":1,"
                                + "\"availabilityStatus\":\"AVAILABLE\"}"), 409, "R6 перед R7");
                assertStatus(send(client, "DELETE", base + "/missing", null), 409, "R6 DELETE");

                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate("DROP TABLE request_positions");
                }
                HttpResponse<String> storageFailure = send(client, "GET", base, null);
                assertStatus(storageFailure, 500, "відмова сховища");
                if (!storageFailure.body().contains("Не вдалося прочитати дані.")
                        || !request.getPositions().isEmpty()) {
                    throw new AssertionError("Відмова читання має бути українською й не змінювати колекцію.");
                }
            } finally {
                server.stop();
            }

            FakePositionStorageService failingStorage = new FakePositionStorageService();
            RentalRequest failingRequest = new RentalRequest(
                    new Event("Помилка", "Київ", LocalDate.now().plusDays(1)), failingStorage) {
                @Override
                public synchronized RentalRequestResult readPositions() {
                    throw new IllegalStateException("unexpected route failure");
                }
            };
            server.start(new EventRentalController(failingRequest, view), port);
            try {
                HttpResponse<String> failure = send(client, "GET", base, null);
                assertStatus(failure, 500, "непередбачена помилка");
                if (!failure.body().contains("Сталася неочікувана помилка сервера.")) {
                    throw new AssertionError("Непередбачений виняток має бути відображений українською виглядом.");
                }
            } finally {
                server.stop();
            }
        } finally {
            Files.deleteIfExists(database);
        }
        System.out.println("JavalinEventRentalWebServerIntegrationTest: успішно.");
    }

    private static int availablePort() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static HttpResponse<String> send(HttpClient client, String method, String url, String body)
            throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json");
        if ("GET".equals(method)) {
            request.GET();
        } else if ("POST".equals(method)) {
            request.POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
        } else if ("PUT".equals(method)) {
            request.PUT(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
        } else {
            request.DELETE();
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static void assertStatus(HttpResponse<String> response, int expected, String operation) {
        if (response.statusCode() != expected) {
            throw new AssertionError(operation + " очікував HTTP " + expected + ", отримано "
                    + response.statusCode() + ": " + response.body());
        }
    }

    private static void assertUnchanged(RentalRequest request, PositionStorageService storage,
                                        int expectedCount, String code) {
        if (storage.readPositions().size() != expectedCount
                || !storage.readPositions().get(0).equipmentCode().equals(code)
                || request.getPositions().size() != expectedCount
                || !request.getPositions().get(0).getEquipment().getId().equals(code)) {
            throw new AssertionError("Відмова HTTP-запиту не має змінювати БД або модель.");
        }
    }
}
