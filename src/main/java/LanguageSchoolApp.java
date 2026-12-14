import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.ProvisionException;

public class LanguageSchoolApp {
    public static void main(String[] args) {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:target/languageschool.db")) {
            runScenario(connection);
        } catch (LessonPersistenceException exception) {
            System.err.println(exception.getMessage());
        } catch (ProvisionException exception) {
            System.err.println(findPersistenceError(exception).getMessage());
        } catch (IOException exception) {
            System.err.println("Не вдалося створити або опублікувати сторінку занять: " + exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Не вдалося підключитися до локальної бази даних занять: " + exception.getMessage());
        }
    }

    private static void runScenario(Connection connection) throws IOException {
        Injector injector = Guice.createInjector(new LanguageSchoolModule(connection));
        Course course = injector.getInstance(Course.class);
        LessonPersistence lessonPersistence = injector.getInstance(LessonPersistence.class);
        Learner learner = new Learner("Олена");
        Methodologist methodologist = new Methodologist(course);
        Teacher teacher = new Teacher();
        VideoConferenceService videoConferenceService = new VideoConferenceService();
        Lesson lesson = new Lesson(1, "Знайомство та привітання", videoConferenceService);

        course.addLesson(lesson);

        System.out.println("Етап 1: Початкове тестування");
        learner.takeInitialLevelTest();

        System.out.println("Етап 2: Формування групи");
        methodologist.formGroupByLevel(learner);

        System.out.println("Етап 3: Проведення заняття");
        teacher.conductLesson(course.getLessons().get(0));

        System.out.println("Етап 4: Перевірка домашнього завдання");
        teacher.checkHomework();

        System.out.println("Етап 5: Підсумкове тестування");
        learner.takeFinalLevelTest();

        System.out.println("Етап 6: Збереження та читання занять");
        course.saveLessons();
        var savedLessons = lessonPersistence.findAllLessons();
        System.out.println("Кількість прочитаних занять: " + savedLessons.size());

        new StaticLessonsPage(Path.of("target", "lessons.html")).publish(savedLessons);
        System.out.println("Сторінку занять створено: target/lessons.html");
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
}
