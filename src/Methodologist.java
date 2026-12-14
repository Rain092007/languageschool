public class Methodologist extends Participant implements ILanguageLevel {
    private String level;
    private Course course;

    public Methodologist() {
        super("Методист");
    }

    public Methodologist(Course course) {
        this();
        setCourse(course);
    }

    public Methodologist(String name, Course course) {
        super(name);
        setCourse(course);
    }

    public void formGroupByLevel(Learner learner) {
        if (learner == null) {
            System.out.println("Не можна зарахувати: слухача не визначено.");
            return;
        }
        if (course == null) {
            System.out.println("Не можна зарахувати слухача: курс не призначено.");
            return;
        }
        if (learner.getLevel() == null) {
            System.out.println("Не можна зарахувати слухача: його рівень ще не визначено.");
            return;
        }
        if (!course.getLevel().equals(learner.getLevel())) {
            System.out.println("Рівень слухача не збігається з рівнем курсу.");
            return;
        }
        course.addLearner(learner);
    }

    public void setCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Курс методиста не може бути порожнім.");
        }
        this.course = course;
    }

    @Override
    public String getLevel() {
        return level;
    }

    @Override
    public void setLevel(String level) {
        if (level != null && !level.matches("[ABC][12]")) {
            throw new IllegalArgumentException("Невідомий рівень мови: " + level);
        }
        this.level = level;
    }

    @Override
    public String getRoleName() {
        return "Методист";
    }
}
