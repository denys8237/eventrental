package com.eventrental.view;

import java.util.Map;

/** Нейтральна HTTP-відповідь без знань Javalin і Jackson. */
public record EventRentalWebResponse(int statusCode, Map<String, Object> data) {
    public int getStatusCode() {
        return statusCode;
    }

    public Map<String, Object> getData() {
        return data;
    }
}
