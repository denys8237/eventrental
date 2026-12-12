package com.eventrental.tests;

/** Запускає всі прості перевірки без сторонніх бібліотек. */
public class EventRentalTestRunner {
    public static void main(String[] args) {
        try {
            DemoDataTest.run();
            DemoRequestTest.run();
            RentalRequestTest.run();
            RequestPositionTest.run();
            com.eventrental.tests.unit.HtmlGeneratorTest.run();
            AvailabilityServiceTest.run();
            EquipmentSetServiceTest.run();
            RentalRequestStateTest.run();
            DamageServiceTest.run();
            EventRentalIntegrationTest.run();
            CliContractTest.run();
            DemoConsoleContractTest.run();
            com.eventrental.tests.integration.GuiceFactoryIntegrationTest.run();
            com.eventrental.tests.integration.SQLitePositionStorageIntegrationTest.run();
            com.eventrental.tests.integration.HtmlGeneratorIntegrationTest.run();
            com.eventrental.MainFailureContractTest.run();
            DocumentationContractTest.run();
            System.out.println("Усі тестові сценарії пройдені успішно.");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("Тестування завершилось помилкою: " + e.getMessage());
            System.exit(1);
        }
    }
}
