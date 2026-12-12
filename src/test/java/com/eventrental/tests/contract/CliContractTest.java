package com.eventrental.tests;

import com.eventrental.demo.DemoApplication;
import com.eventrental.demo.DemoData;
import com.eventrental.model.RentalRequest;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.OperationResult;
import com.eventrental.tests.support.FakePositionStorageService;
import com.eventrental.web.StaticHtmlGenerator;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Контрактні перевірки текстового формату результату CLI. */
public class CliContractTest {
    public static void run() {
        OperationResult success = OperationResult.success("Успіх");
        OperationResult failure = OperationResult.failure("Помилка");
        if (!success.isSuccess() || !"Успіх".equals(success.getMessage())) throw new AssertionError("Невірний успішний контракт.");
        if (failure.isSuccess() || !"Помилка".equals(failure.getMessage())) throw new AssertionError("Невірний контракт помилки.");
        assertFinalSuccessLines();
        assertHtmlFailureStopsSuccessOutput();
        System.out.println("Contract-тест CLI: успішно.");
    }

    private static void assertFinalSuccessLines() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        FakePositionStorageService storage = new FakePositionStorageService();
        String output = capture(() -> new DemoApplication(repository,
                event -> new RentalRequest(event, storage), storage, new StaticHtmlGenerator(storage)).run());
        String ending = "УСПІХ: Дані збережено у target/eventrental.db"
                + System.lineSeparator()
                + "УСПІХ: Вебсторінку створено: target/eventrental.html"
                + System.lineSeparator();
        if (!output.endsWith(ending)) throw new AssertionError("Фінальні рядки БД та HTML мають зберігати точний порядок.");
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
