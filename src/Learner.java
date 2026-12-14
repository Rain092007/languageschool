public class Learner extends Participant implements ILanguageLevel {
    private String level;

    public Learner() {
        super("Слухач");
    }

    public Learner(String name) {
        super(name);
    }

    public void takeInitialLevelTest() {
        System.out.println("Початкове тестування слухача.");
        setLevel("A2");
        System.out.println("Визначений рівень: " + level);
    }

    public void takeFinalLevelTest() {
        System.out.println("Тест пройдено");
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
        return "Слухач";
    }
}
