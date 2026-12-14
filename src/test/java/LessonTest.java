import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LessonTest {
    @Test
    void requiresPositiveIdAndNonEmptyTopic() {
        assertThrows(IllegalArgumentException.class, () -> new Lesson(0, "Тема", null));
        assertThrows(IllegalArgumentException.class, () -> new Lesson(-1, "Тема", null));
        assertThrows(IllegalArgumentException.class, () -> new Lesson(1, " ", null));
    }

    @Test
    void exposesIdAndTopicWithoutChangingConferenceBehavior() {
        Lesson lesson = new Lesson(7, "Тема заняття", null);

        assertEquals(7, lesson.getId());
        assertEquals("Тема заняття", lesson.getTopic());
    }
}
