import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LanguageSchoolWebServerTest {
    private Connection connection;
    private JavalinLanguageSchoolWebServer server;
    private int port;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        Course course = new Course(new SQLiteLessonPersistence(connection));
        LanguageSchoolController controller = new LanguageSchoolController(course, new LanguageSchoolWebView());
        server = new JavalinLanguageSchoolWebServer();
        port = findAvailablePort();
        server.start(controller, port);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (server != null) {
            server.close();
        }
        if (connection != null) {
            connection.close();
        }
    }

    @Test
    void servesEmptyAndPopulatedReadsAndStaticResources() throws Exception {
        HttpResponse<String> empty = request("GET", "/api/languageschool", null);
        assertEquals(200, empty.statusCode());
        assertTrue(empty.body().contains("\"lessons\":[]"));

        assertEquals(200, request("GET", "/", null).statusCode());
        assertTrue(request("GET", "/", null).body().contains("Занять ще немає"));
        assertTrue(request("GET", "/script.js", null).body().contains("api/languageschool"));
        assertTrue(request("GET", "/style.css", null).body().contains("--accent"));
    }

    @Test
    void supportsCreateUpdateAndDeleteWithValidationAndNotFoundResults() throws Exception {
        HttpResponse<String> added = request("POST", "/api/languageschool",
                "{\"id\":1,\"topic\":\"Знайомство\"}");
        assertEquals(201, added.statusCode());
        assertTrue(added.body().contains("Заняття додано."));
        assertEquals(201, request("POST", "/api/languageschool",
                "{\"id\":2,\"topic\":\"Граматика\"}").statusCode());

        assertEquals(400, request("POST", "/api/languageschool",
                "{\"id\":1,\"topic\":\"Дублікат\"}").statusCode());
        assertEquals(400, request("POST", "/api/languageschool",
                "{\"id\":2,\"topic\":\"   \"}").statusCode());
        assertTrue(request("GET", "/api/languageschool", null).body().contains("Знайомство"));

        assertEquals(200, request("PUT", "/api/languageschool/1",
                "{\"id\":1,\"topic\":\"Привітання\"}").statusCode());
        assertEquals(400, request("PUT", "/api/languageschool/1",
                "{\"id\":2,\"topic\":\"Інша тема\"}").statusCode());
        assertEquals(404, request("PUT", "/api/languageschool/9",
                "{\"id\":9,\"topic\":\"Відсутнє\"}").statusCode());
        assertTrue(request("GET", "/api/languageschool", null).body().contains("Привітання"));

        assertEquals(200, request("DELETE", "/api/languageschool/1", null).statusCode());
        assertEquals(404, request("DELETE", "/api/languageschool/1", null).statusCode());
        HttpResponse<String> remaining = request("GET", "/api/languageschool", null);
        assertTrue(remaining.body().contains("Граматика"));
        assertTrue(!remaining.body().contains("Привітання"));
    }

    @Test
    void rejectsMalformedJsonAndInvalidRouteIds() throws Exception {
        assertEquals(400, request("POST", "/api/languageschool", "{").statusCode());
        assertEquals(400, request("POST", "/api/languageschool", "{}").statusCode());
        assertEquals(400, request("DELETE", "/api/languageschool/invalid", null).statusCode());
    }

    @Test
    void reportsAnOccupiedPortDuringStartup() throws Exception {
        try (ServerSocket occupied = new ServerSocket(0)) {
            JavalinLanguageSchoolWebServer conflictingServer = new JavalinLanguageSchoolWebServer();
            Course course = new Course(new SQLiteLessonPersistence(connection));
            LanguageSchoolController controller = new LanguageSchoolController(course, new LanguageSchoolWebView());

            try {
                conflictingServer.start(controller, occupied.getLocalPort());
                throw new AssertionError("Запуск на зайнятому порту мав завершитися помилкою.");
            } catch (RuntimeException expected) {
                assertTrue(hasBindException(expected));
            } finally {
                conflictingServer.close();
            }
        }
    }

    private HttpResponse<String> request(String method, String path, String body) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body != null) {
            builder.header("Content-Type", "application/json; charset=utf-8");
        }
        HttpRequest request = body == null
                ? builder.method(method, HttpRequest.BodyPublishers.noBody()).build()
                : builder.method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static int findAvailablePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static boolean hasBindException(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.net.BindException) {
                return true;
            }
        }
        return false;
    }
}
