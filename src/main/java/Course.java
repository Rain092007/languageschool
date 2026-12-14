import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.google.inject.Inject;

public class Course {
    private final String title;
    private final String level;
    private final LessonPersistence lessonPersistence;
    private final List<Lesson> lessons = new ArrayList<>();
    private final List<Learner> learners = new ArrayList<>();

    @Inject
    public Course(LessonPersistence lessonPersistence) {
        this("Демонстраційний курс", "A2", lessonPersistence);
    }

    public Course(String title, String level, LessonPersistence lessonPersistence) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва курсу не може бути порожньою.");
        }
        if (level == null || !level.matches("[ABC][12]")) {
            throw new IllegalArgumentException("Рівень курсу має бути одним із A1, A2, B1, B2, C1 або C2.");
        }
        if (lessonPersistence == null) {
            throw new IllegalArgumentException("Сервіс збереження занять не може бути порожнім.");
        }
        this.title = title;
        this.level = level;
        this.lessonPersistence = lessonPersistence;
    }

    public void addLesson(Lesson lesson) {
        if (lesson == null) {
            throw new IllegalArgumentException("Не можна додати порожнє заняття.");
        }
        lessons.add(lesson);
    }

    public void addLearner(Learner learner) {
        if (learner == null) {
            throw new IllegalArgumentException("Не можна додати порожнього слухача.");
        }
        for (Learner enrolledLearner : learners) {
            if (enrolledLearner == learner) {
                System.out.println("Слухач уже зарахований на курс.");
                return;
            }
        }
        learners.add(learner);
        System.out.println("Слухача зараховано на курс «" + title + "» рівня " + level + ".");
    }

    public String getTitle() {
        return title;
    }

    public String getLevel() {
        return level;
    }

    public List<Lesson> getLessons() {
        return Collections.unmodifiableList(lessons);
    }

    public void saveLessons() {
        lessonPersistence.saveLessons(List.copyOf(lessons));
    }

    public List<Learner> getLearners() {
        return Collections.unmodifiableList(learners);
    }
}
