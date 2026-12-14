package com.eventrental.web;

import com.eventrental.controller.EventRentalController;

/** Запускає вебінтерфейс для переданого контролера на заданому порту. */
public interface EventRentalWebServer {
    void start(EventRentalController controller, int port);
    void stop();
}
