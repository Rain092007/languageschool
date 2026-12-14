import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class CoursePersistenceTest {
    @Test
    void loadsLessonsAndSupportsCompleteCrudWithAnImmutableIdentifier() {
        InMemoryLessonPersistence persistence = new InMemoryLessonPersistence();
        persistence.rows.put(4, new Lesson(4, "Початкова тема"));
        Course course = new Course(persistence);

        assertEquals("Англійська мова", course.getTitle());
        assertEquals("B1", course.getLevel());
        assertEquals(List.of(4), course.getLessons().stream().map(Lesson::getId).toList());

        Lesson added = new Lesson(7, "Знайомство");
        assertTrue(course.addLesson(added).isSuccessful());
        assertEquals(List.of(4, 7), course.readLessons().getData().stream().map(Lesson::getId).toList());

        Lesson updated = new Lesson(7, "Привітання");
        assertTrue(course.updateLesson(7, updated).isSuccessful());
        assertEquals("Привітання", course.readLessons().getData().get(1).getTopic());
        assertFalse(course.updateLesson(7, new Lesson(8, "Інший ID")).isSuccessful());
        assertEquals("Привітання", persistence.rows.get(7).getTopic());

        assertTrue(course.deleteLesson(7).isSuccessful());
        assertFalse(course.deleteLesson(7).isSuccessful());
        assertEquals(List.of(4), persistence.rows.keySet().stream().toList());
    }

    @Test
    void rejectsDuplicateIdsAndMissingLessonsWithoutChangingPersistence() {
        InMemoryLessonPersistence persistence = new InMemoryLessonPersistence();
        Course course = new Course(persistence);
        course.addLesson(new Lesson(1, "Тема"));

        LessonOperationResult<Lesson> duplicate = course.addLesson(new Lesson(1, "Дублікат"));
        assertFalse(duplicate.isSuccessful());
        assertEquals(LessonOperationResult.FailureType.VALIDATION, duplicate.getFailureType());
        assertFalse(course.updateLesson(2, new Lesson(2, "Немає")).isSuccessful());
        assertFalse(course.deleteLesson(2).isSuccessful());
        assertEquals("Тема", persistence.rows.get(1).getTopic());
        assertEquals(1, persistence.rows.size());
    }

    @Test
    void persistenceFailureLeavesBothDatabaseAndCourseStateUnchanged() {
        InMemoryLessonPersistence persistence = new InMemoryLessonPersistence();
        Course course = new Course(persistence);
        persistence.failInsert = true;

        LessonOperationResult<Lesson> result = course.addLesson(new Lesson(9, "Не збережено"));

        assertFalse(result.isSuccessful());
        assertEquals(LessonOperationResult.FailureType.PERSISTENCE, result.getFailureType());
        assertTrue(course.getLessons().isEmpty());
        assertTrue(persistence.rows.isEmpty());
    }

    @Test
    void deniesChangesWhenTheCourseHasNotBeenCreated() {
        InMemoryLessonPersistence persistence = new InMemoryLessonPersistence();
        Course course = new Course(null, null, persistence);

        LessonOperationResult<Lesson> result = course.addLesson(new Lesson(9, "Не додається"));

        assertFalse(result.isSuccessful());
        assertEquals(LessonOperationResult.FailureType.COURSE_UNAVAILABLE, result.getFailureType());
        assertTrue(persistence.rows.isEmpty());
    }

    @Test
    void retainsImmutableSnapshotsForLegacySaveLessonsOperation() {
        InMemoryLessonPersistence persistence = new InMemoryLessonPersistence();
        Course course = new Course(persistence);
        Lesson lesson = new Lesson(3, "Привітання");
        course.addLesson(lesson);

        course.saveLessons();

        assertEquals(List.of(lesson), persistence.savedLessons);
        assertThrows(UnsupportedOperationException.class, () -> persistence.savedLessons.add(lesson));
    }

    private static class InMemoryLessonPersistence implements LessonPersistence {
        private final Map<Integer, Lesson> rows = new LinkedHashMap<>();
        private List<Lesson> savedLessons = List.of();
        private boolean failInsert;

        @Override
        public void saveLessons(List<Lesson> lessons) {
            savedLessons = List.copyOf(lessons);
            rows.clear();
            lessons.forEach(lesson -> rows.put(lesson.getId(), lesson));
        }

        @Override
        public List<Lesson> findAllLessons() {
            return new ArrayList<>(rows.values());
        }

        @Override
        public void insertLesson(Lesson lesson) {
            if (failInsert) {
                throw new LessonPersistenceException("Тестовий збій.", new IllegalStateException());
            }
            if (rows.putIfAbsent(lesson.getId(), lesson) != null) {
                throw new LessonPersistenceException("Дублікат.", new IllegalStateException());
            }
        }

        @Override
        public boolean updateLesson(int id, String topic) {
            Lesson current = rows.get(id);
            if (current == null) {
                return false;
            }
            rows.put(id, new Lesson(id, topic));
            return true;
        }

        @Override
        public boolean deleteLesson(int id) {
            return rows.remove(id) != null;
        }
    }
}
