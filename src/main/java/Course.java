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
        this("Англійська мова", "B1", lessonPersistence);
    }

    public Course(String title, String level, LessonPersistence lessonPersistence) {
        if (title != null && title.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва курсу не може бути порожньою.");
        }
        if (level != null && !level.matches("[ABC][12]")) {
            throw new IllegalArgumentException("Рівень курсу має бути одним із A1, A2, B1, B2, C1 або C2.");
        }
        if (lessonPersistence == null) {
            throw new IllegalArgumentException("Сервіс збереження занять не може бути порожнім.");
        }
        this.title = title;
        this.level = level;
        this.lessonPersistence = lessonPersistence;
        this.lessons.addAll(lessonPersistence.findAllLessons());
    }

    public synchronized LessonOperationResult<List<Lesson>> readLessons() {
        try {
            List<Lesson> loadedLessons = lessonPersistence.findAllLessons();
            lessons.clear();
            lessons.addAll(loadedLessons);
            return LessonOperationResult.success(List.copyOf(lessons), "Заняття отримано.");
        } catch (LessonPersistenceException exception) {
            return LessonOperationResult.failure(
                    LessonOperationResult.FailureType.PERSISTENCE,
                    "Не вдалося прочитати заняття з бази даних.");
        }
    }

    public synchronized LessonOperationResult<Lesson> addLesson(Lesson lesson) {
        if (!isAvailable()) {
            return courseUnavailable();
        }
        if (lesson == null) {
            return validationFailure("Заняття не може бути порожнім.");
        }
        LessonOperationResult<List<Lesson>> current = readLessons();
        if (!current.isSuccessful()) {
            return LessonOperationResult.failure(current.getFailureType(), current.getMessage());
        }
        if (lessons.stream().anyMatch(existing -> existing.getId() == lesson.getId())) {
            return validationFailure("Заняття з таким ідентифікатором уже існує.");
        }
        try {
            lessonPersistence.insertLesson(lesson);
            lessons.add(lesson);
            return LessonOperationResult.success(lesson, "Заняття додано.");
        } catch (LessonPersistenceException exception) {
            return persistenceFailure();
        }
    }

    public synchronized LessonOperationResult<Lesson> updateLesson(int id, Lesson lesson) {
        if (!isAvailable()) {
            return courseUnavailable();
        }
        if (lesson == null || id <= 0 || lesson.getId() != id) {
            return validationFailure("Ідентифікатор заняття має збігатися з ідентифікатором запиту.");
        }
        LessonOperationResult<List<Lesson>> current = readLessons();
        if (!current.isSuccessful()) {
            return LessonOperationResult.failure(current.getFailureType(), current.getMessage());
        }
        if (lessons.stream().noneMatch(existing -> existing.getId() == id)) {
            return notFound();
        }
        try {
            if (!lessonPersistence.updateLesson(id, lesson.getTopic())) {
                return notFound();
            }
            lessons.replaceAll(existing -> existing.getId() == id ? lesson : existing);
            return LessonOperationResult.success(lesson, "Заняття оновлено.");
        } catch (LessonPersistenceException exception) {
            return persistenceFailure();
        }
    }

    public synchronized LessonOperationResult<Boolean> deleteLesson(int id) {
        if (!isAvailable()) {
            return courseUnavailable();
        }
        if (id <= 0) {
            return validationFailure("Ідентифікатор заняття має бути додатним числом.");
        }
        LessonOperationResult<List<Lesson>> current = readLessons();
        if (!current.isSuccessful()) {
            return LessonOperationResult.failure(current.getFailureType(), current.getMessage());
        }
        if (lessons.stream().noneMatch(lesson -> lesson.getId() == id)) {
            return notFound();
        }
        try {
            if (!lessonPersistence.deleteLesson(id)) {
                return notFound();
            }
            lessons.removeIf(lesson -> lesson.getId() == id);
            return LessonOperationResult.success(true, "Заняття видалено.");
        } catch (LessonPersistenceException exception) {
            return persistenceFailure();
        }
    }

    private boolean isAvailable() {
        return title != null && !title.isBlank() && level != null && !level.isBlank();
    }

    private <T> LessonOperationResult<T> courseUnavailable() {
        return LessonOperationResult.failure(
                LessonOperationResult.FailureType.COURSE_UNAVAILABLE,
                "Зміна заборонена: курс не створено.");
    }

    private <T> LessonOperationResult<T> validationFailure(String message) {
        return LessonOperationResult.failure(LessonOperationResult.FailureType.VALIDATION, message);
    }

    private <T> LessonOperationResult<T> notFound() {
        return LessonOperationResult.failure(LessonOperationResult.FailureType.NOT_FOUND, "Об'єкт не знайдено.");
    }

    private <T> LessonOperationResult<T> persistenceFailure() {
        return LessonOperationResult.failure(
                LessonOperationResult.FailureType.PERSISTENCE,
                "Не вдалося зберегти зміни до бази даних.");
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
        return List.copyOf(lessons);
    }

    public void saveLessons() {
        lessonPersistence.saveLessons(List.copyOf(lessons));
    }

    public List<Learner> getLearners() {
        return Collections.unmodifiableList(learners);
    }
}
