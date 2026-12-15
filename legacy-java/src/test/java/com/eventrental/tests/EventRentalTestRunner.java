package com.eventrental.tests;

/** Запускає всі прості перевірки без сторонніх бібліотек. */
public class EventRentalTestRunner {
    public static void main(String[] args) {
        try {
            com.eventrental.tests.unit.RentalRequestTest.run();
            RequestPositionTest.run();
            RentalRequestStateTest.run();
            AvailabilityServiceTest.run();
            DamageServiceTest.run();
            EquipmentSetServiceTest.run();
            EventRentalIntegrationTest.run();
            com.eventrental.tests.integration.GuiceFactoryIntegrationTest.run();
            com.eventrental.tests.integration.SQLitePositionStorageIntegrationTest.run();
            com.eventrental.tests.contract.EventRentalControllerTest.run();
            com.eventrental.tests.unit.EventRentalWebViewTest.run();
            com.eventrental.tests.integration.JavalinEventRentalWebServerIntegrationTest.run();
            com.eventrental.tests.integration.RentalRequestConcurrencyTest.run();
            com.eventrental.MainFailureContractTest.run();
            com.eventrental.tests.contract.DocumentationContractTest.run();
            System.out.println("Усі тестові сценарії пройдені успішно.");
        } catch (AssertionError | Exception e) {
            System.err.println("Тестування завершилось помилкою: " + e.getMessage());
            System.exit(1);
        }
    }
}
