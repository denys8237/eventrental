package com.eventrental.web;

import com.eventrental.service.PositionStorageService;
import com.eventrental.service.RequestPositionRow;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Створює локальну UTF-8 HTML-таблицю з рядків сховища. */
public class StaticHtmlGenerator {
    private final PositionStorageService storage;

    public StaticHtmlGenerator(PositionStorageService storage) {
        this.storage = storage;
    }

    public void generate() {
        List<RequestPositionRow> rows = storage.readPositions();
        StringBuilder html = new StringBuilder();
        html.append("<!doctype html>\n<html lang=\"uk\">\n<head>\n<meta charset=\"UTF-8\">\n");
        html.append("<title>EventRental — позиції заявок</title>\n");
        html.append("<style>table, th, td { border: 1px solid black; border-collapse: collapse; }</style>\n");
        html.append("</head>\n<body>\n<h1>Позиції заявок</h1>\n<table><thead><tr><th>rental_request_id</th><th>equipment_code</th>");
        html.append("<th>equipment_name</th><th>requested_quantity</th><th>availability_status</th></tr></thead><tbody>");
        for (RequestPositionRow row : rows) {
            html.append("<tr><td>").append(escape(row.rentalRequestId()))
                    .append("</td><td>").append(escape(row.equipmentCode()))
                    .append("</td><td>").append(escape(row.equipmentName()))
                    .append("</td><td>").append(escape(String.valueOf(row.requestedQuantity())))
                    .append("</td><td>").append(escape(row.availabilityStatus())).append("</td></tr>");
        }
        html.append("</tbody></table>\n</body>\n</html>");
        try {
            Files.createDirectories(Path.of("target"));
            Files.writeString(Path.of("target/eventrental.html"), html, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Не вдалося створити HTML: " + e.getMessage(), e);
        }
    }

    static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
