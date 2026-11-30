package com.eventrental.tests;

/** Запускає всі прості перевірки без сторонніх бібліотек. */
public class EventRentalTestRunner {
    public static void main(String[] args) {
        try {
            EventRentalUnitTest.run();
            EventRentalIntegrationTest.run();
            CliContractTest.run();
            System.out.println("Усі тестові сценарії пройдені успішно.");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("Тестування завершилось помилкою: " + e.getMessage());
            System.exit(1);
        }
    }
}
