package com.eventrental.tests;

/** Запускає всі прості перевірки без сторонніх бібліотек. */
public class EventRentalTestRunner {
    public static void main(String[] args) {
        try {
            DemoDataTest.run();
            DemoRequestTest.run();
            RentalRequestTest.run();
            RequestPositionTest.run();
            AvailabilityServiceTest.run();
            EquipmentSetServiceTest.run();
            RentalRequestStateTest.run();
            DamageServiceTest.run();
            EventRentalIntegrationTest.run();
            CliContractTest.run();
            DemoConsoleContractTest.run();
            DocumentationContractTest.run();
            System.out.println("Усі тестові сценарії пройдені успішно.");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("Тестування завершилось помилкою: " + e.getMessage());
            System.exit(1);
        }
    }
}
