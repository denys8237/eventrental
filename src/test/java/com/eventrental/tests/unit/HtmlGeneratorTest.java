package com.eventrental.tests.unit;

import com.eventrental.model.Equipment;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RequestPosition;
import com.eventrental.tests.support.FakePositionStorageService;
import com.eventrental.web.StaticHtmlGenerator;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;

/** Перевіряє повний HTML-документ, UTF-8 та екранування текстових клітинок. */
public class HtmlGeneratorTest {
    public static void run() {
        try {
            FakePositionStorageService storage = new FakePositionStorageService();
            RentalRequest request = new RentalRequest(
                    new Event("Тест", "Київ", LocalDate.now().plusDays(1)), storage);
            request.addPosition(new RequestPosition(
                    new Equipment("LIGHT", "Світло & <пульт> \"Pro\" 'X'", "Освітлення"), 2));
            new StaticHtmlGenerator(storage).generate();

            Path output = Path.of("target/eventrental.html");
            String html = Files.readString(output, StandardCharsets.UTF_8);
            for (String required : new String[] {
                    "<head>", "<title>EventRental — позиції заявок</title>", "</head>",
                    "<body>", "<h1>Позиції заявок</h1>", "</body>",
                    "table, th, td { border: 1px solid black;",
                    "<th>rental_request_id</th>", "<th>equipment_code</th>",
                    "<th>equipment_name</th>", "<th>requested_quantity</th>",
                    "<th>availability_status</th>",
                    "Світло &amp; &lt;пульт&gt; &quot;Pro&quot; &#39;X&#39;"
            }) {
                if (!html.contains(required)) throw new AssertionError("HTML не містить обов'язковий елемент: " + required);
            }
            if (html.contains("Світло & <пульт>")
                    || !Arrays.equals(Files.readAllBytes(output), html.getBytes(StandardCharsets.UTF_8))) {
                throw new AssertionError("HTML має екранувати дані та зберігати UTF-8.");
            }
        } catch (Exception e) {
            throw new AssertionError("HtmlGeneratorTest failed: " + e.getMessage(), e);
        }
    }
}
