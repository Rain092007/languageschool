import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.inject.Inject;

public class SQLiteLessonPersistence implements LessonPersistence {
    private final Connection connection;

    @Inject
    public SQLiteLessonPersistence(Connection connection) {
        this.connection = connection;
        initializeSchema();
    }

    private void initializeSchema() {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS lessons (
                        id INTEGER PRIMARY KEY CHECK (id > 0),
                        topic TEXT NOT NULL
                    )
                    """);
        } catch (SQLException exception) {
            throw new LessonPersistenceException("Не вдалося підготувати локальну базу даних занять.", exception);
        }
    }

    @Override
    public void saveLessons(List<Lesson> lessons) {
        if (lessons == null) {
            throw new IllegalArgumentException("Список занять не може бути порожнім.");
        }
        Set<Integer> ids = new HashSet<>();
        for (Lesson lesson : lessons) {
            if (lesson == null) {
                throw new IllegalArgumentException("Список не може містити порожнє заняття.");
            }
            if (!ids.add(lesson.getId())) {
                throw new IllegalArgumentException("Ідентифікатори занять мають бути унікальними.");
            }
        }

        LessonPersistenceException failure = null;
        boolean originalAutoCommit;
        try {
            originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
        } catch (SQLException exception) {
            throw new LessonPersistenceException("Не вдалося розпочати транзакцію збереження занять.", exception);
        }

        try (Statement deleteStatement = connection.createStatement();
             PreparedStatement insertStatement = connection.prepareStatement(
                     "INSERT INTO lessons (id, topic) VALUES (?, ?)")) {
            deleteStatement.executeUpdate("DELETE FROM lessons");
            for (Lesson lesson : lessons) {
                insertStatement.setInt(1, lesson.getId());
                insertStatement.setString(2, lesson.getTopic());
                insertStatement.addBatch();
            }
            insertStatement.executeBatch();
            connection.commit();
        } catch (SQLException exception) {
            try {
                connection.rollback();
            } catch (SQLException rollbackException) {
                exception.addSuppressed(rollbackException);
            }
            failure = new LessonPersistenceException("Не вдалося зберегти заняття; попередні дані відновлено.", exception);
        }

        try {
            connection.setAutoCommit(originalAutoCommit);
        } catch (SQLException exception) {
            if (failure == null) {
                failure = new LessonPersistenceException("Не вдалося завершити транзакцію збереження занять.", exception);
            } else {
                failure.addSuppressed(exception);
            }
        }
        if (failure != null) {
            throw failure;
        }
    }

    @Override
    public List<Lesson> findAllLessons() {
        List<Lesson> lessons = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery("SELECT id, topic FROM lessons ORDER BY id")) {
            while (results.next()) {
                lessons.add(new Lesson(results.getInt("id"), results.getString("topic")));
            }
        } catch (SQLException exception) {
            throw new LessonPersistenceException("Не вдалося прочитати заняття з локальної бази даних.", exception);
        }
        return List.copyOf(lessons);
    }

    @Override
    public synchronized void insertLesson(Lesson lesson) {
        if (lesson == null) {
            throw new IllegalArgumentException("Заняття не може бути порожнім.");
        }
        executeChange("INSERT INTO lessons (id, topic) VALUES (?, ?)", statement -> {
            statement.setInt(1, lesson.getId());
            statement.setString(2, lesson.getTopic());
        }, "Не вдалося додати заняття до локальної бази даних.");
    }

    @Override
    public synchronized boolean updateLesson(int id, String topic) {
        return executeChange("UPDATE lessons SET topic = ? WHERE id = ?", statement -> {
            statement.setString(1, topic);
            statement.setInt(2, id);
        }, "Не вдалося оновити заняття в локальній базі даних.") > 0;
    }

    @Override
    public synchronized boolean deleteLesson(int id) {
        return executeChange("DELETE FROM lessons WHERE id = ?", statement ->
                statement.setInt(1, id),
                "Не вдалося видалити заняття з локальної бази даних.") > 0;
    }

    private int executeChange(
            String sql,
            StatementBinder binder,
            String failureMessage) {
        boolean originalAutoCommit;
        try {
            originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
        } catch (SQLException exception) {
            throw new LessonPersistenceException("Не вдалося розпочати транзакцію зміни заняття.", exception);
        }

        LessonPersistenceException failure = null;
        int affectedRows = 0;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            affectedRows = statement.executeUpdate();
            connection.commit();
        } catch (SQLException exception) {
            try {
                connection.rollback();
            } catch (SQLException rollbackException) {
                exception.addSuppressed(rollbackException);
            }
            failure = new LessonPersistenceException(failureMessage, exception);
        }

        try {
            connection.setAutoCommit(originalAutoCommit);
        } catch (SQLException exception) {
            if (failure == null) {
                failure = new LessonPersistenceException("Не вдалося завершити транзакцію зміни заняття.", exception);
            } else {
                failure.addSuppressed(exception);
            }
        }
        if (failure != null) {
            throw failure;
        }
        return affectedRows;
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
