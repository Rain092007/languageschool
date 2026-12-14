public class Teacher extends Participant implements ILanguageLevel {
    private String level;

    public Teacher() {
        super("Викладач");
    }

    public Teacher(String name) {
        super(name);
    }

    public void conductLesson(Lesson lesson) {
        if (lesson == null) {
            throw new IllegalArgumentException("Заняття не може бути порожнім.");
        }
        lesson.conduct();
    }

    public void checkHomework() {
        System.out.println("Домашнє завдання зараховано");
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
        return "Викладач";
    }
}
