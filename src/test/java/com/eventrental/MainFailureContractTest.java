package com.eventrental;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Перевіряє одноразовий формат відмови та ненульовий код завершення. */
public class MainFailureContractTest {
    public static void run() {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            exitCode = Main.reportFailure("ВІДМОВА: Не вдалося зберегти позицію заявки: причина");
        } finally {
            System.setOut(original);
        }
        String text = output.toString(StandardCharsets.UTF_8);
        if (exitCode != 1 || text.lines().count() != 1
                || !text.startsWith("ВІДМОВА: Не вдалося зберегти позицію заявки: причина")) {
            throw new AssertionError("Помилка має друкуватися один раз і завершуватися кодом 1.");
        }
    }
}
