import java.io.IOException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class JavalinLanguageSchoolWebServer implements LanguageSchoolWebServer, AutoCloseable {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Javalin app;

    @Override
    public void start(LanguageSchoolController controller, int port) {
        app = Javalin.create(config -> {
            config.showJavalinBanner = false;
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/";
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });
        });
        app.get("/api/languageschool", context -> respond(context, controller.getLessons()));
        app.post("/api/languageschool", context -> {
            JsonNode body = readBody(context.body());
            if (body == null || !body.isObject()) {
                respond(context, controller.addLesson(null, null));
                return;
            }
            Integer id = integerValue(body.get("id"));
            String topic = textValue(body.get("topic"));
            respond(context, controller.addLesson(id, topic));
        });
        app.put("/api/languageschool/{id}", context -> {
            Integer routeId = parseInteger(context.pathParam("id"));
            JsonNode body = readBody(context.body());
            if (body == null || !body.isObject()) {
                respond(context, controller.updateLesson(routeId, null, null));
                return;
            }
            respond(context, controller.updateLesson(
                    routeId,
                    integerValue(body.get("id")),
                    textValue(body.get("topic"))));
        });
        app.delete("/api/languageschool/{id}", context ->
                respond(context, controller.deleteLesson(parseInteger(context.pathParam("id")))));
        app.start(port);
    }

    private JsonNode readBody(String body) {
        try {
            return objectMapper.readTree(body);
        } catch (IOException exception) {
            return null;
        }
    }

    private Integer integerValue(JsonNode value) {
        return value != null && value.canConvertToInt() && value.isIntegralNumber() ? value.intValue() : null;
    }

    private String textValue(JsonNode value) {
        return value != null && value.isTextual() ? value.textValue() : null;
    }

    private Integer parseInteger(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void respond(io.javalin.http.Context context, LanguageSchoolWebView.Response response) {
        context.status(response.statusCode())
                .contentType("application/json; charset=utf-8")
                .result(toJson(response.body()));
    }

    private String toJson(Object responseBody) {
        try {
            return objectMapper.writeValueAsString(responseBody);
        } catch (IOException exception) {
            return "{\"message\":\"Не вдалося сформувати відповідь сервера.\"}";
        }
    }

    @Override
    public void close() {
        if (app != null) {
            app.stop();
            app = null;
        }
    }
}
