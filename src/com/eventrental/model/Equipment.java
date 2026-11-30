package com.eventrental.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Тип обладнання та його конкретні одиниці. */
public class Equipment {
    private final String id;
    private final String name;
    private final String category;
    private final List<EquipmentItem> items = new ArrayList<>();

    public Equipment(String id, String name, String category) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Ідентифікатор обладнання обов'язковий.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Назва обладнання обов'язкова.");
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public List<EquipmentItem> getItems() { return Collections.unmodifiableList(items); }

    public void addItem(EquipmentItem item) {
        item.setEquipment(this);
        items.add(item);
    }
}
