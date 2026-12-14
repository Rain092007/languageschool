public abstract class Participant {
    protected final String name;

    protected Participant(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Ім'я учасника не може бути порожнім.");
        }
        this.name = name;
    }

    public abstract String getRoleName();

    public final String getDisplayName() {
        return name + " (" + getRoleName() + ")";
    }
}
