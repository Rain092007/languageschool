public final class LessonOperationResult<T> {
    public enum FailureType {
        VALIDATION,
        NOT_FOUND,
        COURSE_UNAVAILABLE,
        PERSISTENCE
    }

    private final boolean successful;
    private final T data;
    private final String message;
    private final FailureType failureType;

    private LessonOperationResult(boolean successful, T data, String message, FailureType failureType) {
        this.successful = successful;
        this.data = data;
        this.message = message;
        this.failureType = failureType;
    }

    public static <T> LessonOperationResult<T> success(T data, String message) {
        return new LessonOperationResult<>(true, data, message, null);
    }

    public static <T> LessonOperationResult<T> failure(FailureType failureType, String message) {
        return new LessonOperationResult<>(false, null, message, failureType);
    }

    public boolean isSuccessful() {
        return successful;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public FailureType getFailureType() {
        return failureType;
    }
}
