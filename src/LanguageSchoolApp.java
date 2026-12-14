public class LanguageSchoolApp {
    public static void main(String[] args) {
        Learner learner = new Learner("Олена");
        Course course = new Course("Демонстраційний курс", "A2");
        Methodologist methodologist = new Methodologist(course);
        Teacher teacher = new Teacher();
        VideoConferenceService videoConferenceService = new VideoConferenceService();
        Lesson lesson = new Lesson("Знайомство та привітання", videoConferenceService);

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
    }
}
