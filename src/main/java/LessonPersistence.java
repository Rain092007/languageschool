import java.util.List;

public interface LessonPersistence {
    void saveLessons(List<Lesson> lessons);

    List<Lesson> findAllLessons();

    void insertLesson(Lesson lesson);

    boolean updateLesson(int id, String topic);

    boolean deleteLesson(int id);
}
