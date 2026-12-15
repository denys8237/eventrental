package com.eventrental.di;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.service.RentalRequestFactory;
import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.ProvisionException;

/** Створює заявку через дочірній Injector із runtime-подією. */
public class GuiceRentalRequestFactory implements RentalRequestFactory {
    private final Injector rootInjector;

    public GuiceRentalRequestFactory(Injector rootInjector) {
        if (rootInjector == null) throw new IllegalArgumentException("Кореневий Injector обов'язковий.");
        this.rootInjector = rootInjector;
    }

    @Override
    public RentalRequest create(Event event) {
        try {
            Injector child = rootInjector.createChildInjector(new AbstractModule() {
                @Override
                protected void configure() {
                    bind(Event.class).toInstance(event);
                }
            });
            return child.getInstance(RentalRequest.class);
        } catch (ProvisionException e) {
            Throwable cause = e;
            while (cause.getCause() != null) {
                cause = cause.getCause();
                if (cause instanceof IllegalArgumentException domainException) {
                    throw domainException;
                }
            }
            throw e;
        }
    }
}
