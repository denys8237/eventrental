package com.eventrental;

import com.eventrental.demo.DemoData;
import com.eventrental.demo.DemoApplication;
import com.eventrental.repository.InMemoryRentalRepository;

/** Точка входу навчального консольного застосунку EventRental. */
public class Main {
    public static void main(String[] args) {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        new DemoApplication(repository).run();
    }
}
