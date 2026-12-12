package com.eventrental.tests;

import com.eventrental.demo.DemoApplication;
import com.eventrental.demo.DemoData;
import com.eventrental.repository.InMemoryRentalRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Функціональний контракт demo-виводу для трьох одиниць обладнання.
 * Час виконання та пропускна здатність навмисно не вимірюються.
 */
public class DemoConsoleContractTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, "UTF-8")) {
            System.setOut(captured);
            new DemoApplication(repository).run();
        } catch (Exception e) {
            throw new AssertionError("Безінтерактивний demo не може бути запущений: " + e.getMessage());
        } finally {
            System.setOut(original);
        }
        String text = output.toString(java.nio.charset.StandardCharsets.UTF_8);
        for (String required : new String[] {
                "LIGHT = 2", "LIGHT-001", "LIGHT-002", "LIGHT-003",
                "Подряпина корпусу", "COMPLETED",
                "=== 1. Заявка організатора ===",
                "=== 2. Перевірка доступності менеджером ===",
                "=== Спроба недопустимого переходу стану ===",
                "=== 3. Монтаж і демонтаж монтажником ===",
                "=== 4. Фіксація пошкоджень після повернення ==="
        }) {
            if (!text.contains(required)) throw new AssertionError("Demo-вивід не містить: " + required);
        }
        int lastHeader = -1;
        for (String header : new String[] {
                "=== 1. Заявка організатора ===",
                "=== 2. Перевірка доступності менеджером ===",
                "=== Спроба недопустимого переходу стану ===",
                "=== 3. Монтаж і демонтаж монтажником ===",
                "=== 4. Фіксація пошкоджень після повернення ==="
        }) {
            int current = text.indexOf(header);
            if (current <= lastHeader) throw new AssertionError("Заголовки demo-сценаріїв не відокремлені або не впорядковані.");
            lastHeader = current;
        }
        boolean foundRefusal = false;
        for (String line : text.split("\\R")) {
            if (line.isBlank() || line.startsWith("===")) continue;
            if (line.startsWith("УСПІХ:")) {
                if (line.substring("УСПІХ:".length()).isBlank()) throw new AssertionError("Порожній результат успішної операції.");
            } else if (line.startsWith("ВІДМОВА:")) {
                foundRefusal = true;
                if (!line.contains("відхилено") || !line.contains("Причина:") || !line.contains("Поточний стан: NEW")) {
                    throw new AssertionError("Відмова має містити дію, причину та наслідок зі станом.");
                }
            } else {
                throw new AssertionError("Операційний рядок має починатися з УСПІХ: або ВІДМОВА:: " + line);
            }
        }
        if (!foundRefusal) throw new AssertionError("Не виведено відмову недопустимого переходу.");
        System.out.println("DemoConsoleContractTest: успішно.");
    }
}
