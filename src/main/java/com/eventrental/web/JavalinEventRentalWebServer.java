package com.eventrental.web;

import com.eventrental.controller.EventRentalController;
import com.eventrental.view.EventRentalWebResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.staticfiles.Location;

/** Javalin-адаптер HTTP/JSON для MVC-контролера. */
@Singleton
public class JavalinEventRentalWebServer implements EventRentalWebServer {
    private final ObjectMapper mapper = new ObjectMapper();
    private Javalin app;
    private EventRentalController controller;

    @Inject
    public JavalinEventRentalWebServer() {
    }

    @Override
    public void start(EventRentalController controller, int port) {
        this.controller = controller;
        app = Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH));
        app.exception(Exception.class, (exception, context) ->
                write(context, this.controller.internalServerError()));
        app.get("/api/EventRental", context -> write(context, this.controller.read()));
        app.post("/api/EventRental", context -> handleMutation(context, false));
        app.put("/api/EventRental/{equipmentCode}", context -> handleMutation(context, true));
        app.delete("/api/EventRental/{equipmentCode}", context ->
                write(context, this.controller.delete(context.pathParam("equipmentCode"))));
        app.start(port);
    }

    @Override
    public void stop() {
        if (app != null) {
            app.stop();
            app = null;
        }
    }

    private void handleMutation(Context context, boolean update) {
        JsonNode body;
        try {
            body = readObject(context);
        } catch (JsonProcessingException exception) {
            write(context, controller.malformedRequest());
            return;
        }
        if (body == null) {
            write(context, controller.malformedRequest());
            return;
        }

        Object code = value(body, "equipmentCode");
        Object name = value(body, "equipmentName");
        Object quantity = value(body, "requestedQuantity");
        Object availability = value(body, "availabilityStatus");
        if (update) {
            write(context, controller.update(context.pathParam("equipmentCode"), code,
                    body.has("equipmentCode"), name, quantity, availability));
        } else {
            write(context, controller.create(code, name, quantity, availability));
        }
    }

    private JsonNode readObject(Context context) throws JsonProcessingException {
        String body = context.body();
        if (body == null || body.isBlank()) return null;
        JsonNode node = mapper.readTree(body);
        return node != null && node.isObject() ? node : null;
    }

    private Object value(JsonNode body, String field) {
        if (!body.has(field) || body.get(field).isNull()) return null;
        JsonNode node = body.get(field);
        if (node.isTextual()) return node.textValue();
        if (node.isNumber()) return node.numberValue();
        if (node.isBoolean()) return node.booleanValue();
        return node;
    }

    private void write(Context context, EventRentalWebResponse response) {
        context.status(response.statusCode());
        context.json(response.data());
    }
}
