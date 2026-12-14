import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SQLiteLessonPersistenceTest {
    private Connection connection;
    private SQLiteLessonPersistence persistence;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        persistence = new SQLiteLessonPersistence(connection);
    }

    @AfterEach
    void tearDown() throws Exception {
        connection.close();
    }

    @Test
    void replacesTheFullSetAndSupportsAnEmptySet() {
        persistence.saveLessons(List.of(
                new Lesson(1, "Перша тема", null),
                new Lesson(2, "Друга тема", null)));
        persistence.saveLessons(List.of(new Lesson(8, "Нова тема", null)));

        assertEquals(List.of(8), persistence.findAllLessons().stream().map(Lesson::getId).toList());
        assertEquals("Нова тема", persistence.findAllLessons().get(0).getTopic());

        persistence.saveLessons(List.of());

        assertEquals(List.of(), persistence.findAllLessons());
    }

    @Test
    void rollsBackWhenBatchInsertFailsAndKeepsThePreviousSnapshot() throws Exception {
        List<Lesson> original = List.of(new Lesson(1, "Збережена тема", null));
        persistence.saveLessons(original);
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TRIGGER reject_lesson BEFORE INSERT ON lessons
                    WHEN NEW.topic = 'збій'
                    BEGIN
                        SELECT RAISE(ABORT, 'тестова помилка');
                    END
                    """);
        }

        assertThrows(LessonPersistenceException.class, () -> persistence.saveLessons(List.of(
                new Lesson(2, "Нова тема", null),
                new Lesson(3, "збій", null))));

        assertEquals(List.of(1), persistence.findAllLessons().stream().map(Lesson::getId).toList());
        assertEquals("Збережена тема", persistence.findAllLessons().get(0).getTopic());
    }

    @Test
    void insertsUpdatesAndDeletesOnlyTheRequestedRows() {
        persistence.insertLesson(new Lesson(1, "Перша тема"));
        persistence.insertLesson(new Lesson(2, "Друга тема"));

        assertEquals(true, persistence.updateLesson(1, "Оновлена тема"));
        assertEquals(false, persistence.updateLesson(9, "Відсутня тема"));
        assertEquals(true, persistence.deleteLesson(2));
        assertEquals(false, persistence.deleteLesson(2));

        assertEquals(List.of(1), persistence.findAllLessons().stream().map(Lesson::getId).toList());
        assertEquals("Оновлена тема", persistence.findAllLessons().get(0).getTopic());
    }

    @Test
    void rollsBackFailedSingleRowInsert() throws Exception {
        persistence.insertLesson(new Lesson(1, "Збережена тема"));
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TRIGGER reject_single_lesson BEFORE INSERT ON lessons
                    WHEN NEW.topic = 'збій'
                    BEGIN
                        SELECT RAISE(ABORT, 'тестова помилка');
                    END
                    """);
        }

        assertThrows(LessonPersistenceException.class,
                () -> persistence.insertLesson(new Lesson(2, "збій")));
        assertEquals(List.of(1), persistence.findAllLessons().stream().map(Lesson::getId).toList());
    }
}
