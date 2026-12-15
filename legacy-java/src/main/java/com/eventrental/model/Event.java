package com.eventrental.model;

import java.time.LocalDate;
import java.util.Objects;

/** Опис заходу та місця його проведення. */
public class Event {
    private final String name;
    private final String location;
    private final LocalDate eventDate;

    public Event(String name, String location, LocalDate eventDate) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Назва заходу не може бути порожньою.");
        if (location == null || location.isBlank()) throw new IllegalArgumentException("Місце проведення не може бути порожнім.");
        if (eventDate == null) throw new IllegalArgumentException("Дата заходу обов'язкова.");
        this.name = name;
        this.location = location;
        this.eventDate = eventDate;
    }

    public String getName() { return name; }
    public String getLocation() { return location; }
    public LocalDate getEventDate() { return eventDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Event event)) return false;
        return Objects.equals(name, event.name) && Objects.equals(location, event.location) && Objects.equals(eventDate, event.eventDate);
    }

    @Override
    public int hashCode() { return Objects.hash(name, location, eventDate); }
}
