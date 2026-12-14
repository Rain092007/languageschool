import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class CoursePersistenceTest {
    @Test
    void savesAnImmutableSnapshotOfItsLessonsThroughTheInterface() {
        RecordingLessonPersistence persistence = new RecordingLessonPersistence();
        Course course = new Course(persistence);
        Lesson lesson = new Lesson(3, "Привітання", null);
        course.addLesson(lesson);

        course.saveLessons();

        assertEquals(List.of(lesson), persistence.savedLessons);
        assertThrows(UnsupportedOperationException.class, () -> persistence.savedLessons.add(lesson));
    }

    private static class RecordingLessonPersistence implements LessonPersistence {
        private List<Lesson> savedLessons = List.of();

        @Override
        public void saveLessons(List<Lesson> lessons) {
            savedLessons = lessons;
        }

        @Override
        public List<Lesson> findAllLessons() {
            return new ArrayList<>(savedLessons);
        }
    }
}
