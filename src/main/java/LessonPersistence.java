import java.util.List;

public interface LessonPersistence {
    void saveLessons(List<Lesson> lessons);

    List<Lesson> findAllLessons();
}
