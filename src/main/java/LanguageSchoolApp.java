import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.ProvisionException;

public class LanguageSchoolApp {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        Connection connection = null;
        try {
            Files.createDirectories(Path.of("target"));
            connection = DriverManager.getConnection("jdbc:sqlite:target/languageschool.db");
            Injector injector = Guice.createInjector(new LanguageSchoolModule(connection));
            Course course = injector.getInstance(Course.class);
            LanguageSchoolWebServer webServer = injector.getInstance(LanguageSchoolWebServer.class);
            LanguageSchoolWebView webView = new LanguageSchoolWebView();
            LanguageSchoolController controller = new LanguageSchoolController(course, webView);
            webServer.start(controller, PORT);
            System.out.println("Вебсервер онлайн-школи запущено: http://localhost:" + PORT + "/");
        } catch (ProvisionException exception) {
            System.err.println("Не вдалося запустити вебзастосунок: " + findPersistenceError(exception).getMessage());
            closeConnection(connection);
        } catch (SQLException exception) {
            System.err.println("Не вдалося підключитися до локальної бази даних занять.");
            closeConnection(connection);
        } catch (RuntimeException exception) {
            if (causedByBindException(exception)) {
                System.err.println("Порт " + PORT + " зайнятий. Завершення роботи вебзастосунку.");
            } else {
                System.err.println("Не вдалося запустити вебсервер: " + exception.getMessage());
            }
            closeConnection(connection);
        } catch (Exception exception) {
            System.err.println("Не вдалося запустити вебзастосунок: " + exception.getMessage());
            closeConnection(connection);
        }
    }

    private static LessonPersistenceException findPersistenceError(ProvisionException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof LessonPersistenceException persistenceException) {
                return persistenceException;
            }
            cause = cause.getCause();
        }
        return new LessonPersistenceException(
                "Не вдалося налаштувати збереження занять через Guice.", exception);
    }

    private static boolean causedByBindException(Throwable exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof java.net.BindException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException exception) {
                System.err.println("Не вдалося закрити з’єднання з локальною базою даних.");
            }
        }
    }
}
