package com.eventrental.model;

/** Абстрактний учасник предметної області з спільними даними ролі. */
public abstract class RentalParticipant {
    private final String id;
    private final String name;

    protected RentalParticipant(String id, String name) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Ідентифікатор учасника обов'язковий.");
        this.id = id;
        this.name = name;
    }

    public final String getId() { return id; }
    public String getName() { return name; }
    public abstract String getRoleName();

    /** Перевантажена форма для показу повного опису участника. */
    public String getParticipantDescription(boolean includeName) {
        return includeName ? getRoleName() + ": " + name : getRoleName();
    }

    /** Реальна форма для показу опису учасника без назви ролі. */
    public String getParticipantDescription() {
        return name;
    }
}
