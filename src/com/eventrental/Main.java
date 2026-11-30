package com.eventrental;

import com.eventrental.cli.ConsoleApplication;
import com.eventrental.demo.DemoData;
import com.eventrental.repository.InMemoryRentalRepository;

/** Точка входу навчального консольного застосунку EventRental. */
public class Main {
    public static void main(String[] args) {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        ConsoleApplication application = new ConsoleApplication(repository);
        application.run();
    }
}
