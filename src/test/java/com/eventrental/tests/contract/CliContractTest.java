package com.eventrental.tests;

import com.eventrental.demo.DemoApplication;
import com.eventrental.demo.DemoData;
import com.eventrental.cli.ConsoleApplication;
import com.eventrental.model.RentalRequest;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.OperationResult;
import com.eventrental.tests.support.FakePositionStorageService;
import com.eventrental.web.StaticHtmlGenerator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** Контрактні перевірки текстового формату результату CLI. */
public class CliContractTest {
    public static void run() {
        OperationResult success = OperationResult.success("Успіх");
        OperationResult failure = OperationResult.failure("Помилка");
        if (!success.isSuccess() || !"Успіх".equals(success.getMessage())) throw new AssertionError("Невірний успішний контракт.");
        if (failure.isSuccess() || !"Помилка".equals(failure.getMessage())) throw new AssertionError("Невірний контракт помилки.");
        assertPositionSaveFailureIsPrefixedOnce();
        assertHtmlFailureStopsSuccessOutput();
        System.out.println("Contract-тест CLI: успішно.");
    }

    private static void assertPositionSaveFailureIsPrefixedOnce() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        FakePositionStorageService storage = new FakePositionStorageService();
        storage.failNextSave("диск недоступний");
        String input = String.join("\n", "1", "1", "Тестова подія", "Тестове місце",
                LocalDate.now().plusDays(1).toString(), "INVALID", "1", "LIGHT", "2", "", "0", "0", "");
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(captured);
            new ConsoleApplication(repository, event -> new RentalRequest(event, storage), storage).run();
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }

        String text = output.toString(StandardCharsets.UTF_8);
        String saveFailure = "ВІДМОВА: Не вдалося зберегти позицію заявки: диск недоступний";
        long matchingSaveFailures = text.split(java.util.regex.Pattern.quote(saveFailure), -1).length - 1;
        if (matchingSaveFailures != 1 || text.contains("ВІДМОВА: ВІДМОВА:")) {
            throw new AssertionError("CLI має вивести одну помилку збереження з одним префіксом ВІДМОВА:.");
        }
        if (!text.contains("Тип обладнання не знайдено.")
                || text.contains("ВІДМОВА: Тип обладнання не знайдено.")) {
            throw new AssertionError("Інше повідомлення CLI не має змінюватися.");
        }
    }

    private static void assertHtmlFailureStopsSuccessOutput() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        FakePositionStorageService storage = new FakePositionStorageService();
        storage.failReads("Помилка читання SQLite: тест");
        RuntimeException failure = null;
        String output;
        try {
            output = capture(() -> new DemoApplication(repository,
                    event -> new RentalRequest(event, storage), storage, new StaticHtmlGenerator(storage)).run());
        } catch (RuntimeException e) {
            failure = e;
            output = "";
        }
        if (failure == null || !failure.getMessage().contains("Помилка читання SQLite: тест")) {
            throw new AssertionError("Помилка читання HTML-даних має передатися обробнику Main.");
        }
        if (output.contains("УСПІХ: Дані збережено у target/eventrental.db")
                || output.contains("УСПІХ: Вебсторінку створено: target/eventrental.html")) {
            throw new AssertionError("При помилці читання успішні рядки не мають друкуватися.");
        }
    }

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            action.run();
        } finally {
            System.setOut(original);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
