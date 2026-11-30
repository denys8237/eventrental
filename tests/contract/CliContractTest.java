package com.eventrental.tests;

import com.eventrental.service.OperationResult;

/** Контрактні перевірки текстового формату результату CLI. */
public class CliContractTest {
    public static void run() {
        OperationResult success = OperationResult.success("Успіх");
        OperationResult failure = OperationResult.failure("Помилка");
        if (!success.isSuccess() || !"Успіх".equals(success.getMessage())) throw new AssertionError("Невірний успішний контракт.");
        if (failure.isSuccess() || !"Помилка".equals(failure.getMessage())) throw new AssertionError("Невірний контракт помилки.");
        System.out.println("Contract-тест CLI: успішно.");
    }
}
