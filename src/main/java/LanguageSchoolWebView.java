import java.util.List;
import java.util.Map;

public class LanguageSchoolWebView {
    public Response renderRead(LessonOperationResult<List<Lesson>> result) {
        if (!result.isSuccessful()) {
            return failure(result);
        }
        return new Response(200, Map.of("lessons", result.getData()));
    }

    public Response renderAdded(LessonOperationResult<Lesson> result) {
        return renderLesson(result, 201);
    }

    public Response renderUpdated(LessonOperationResult<Lesson> result) {
        return renderLesson(result, 200);
    }

    public Response renderDeleted(LessonOperationResult<Boolean> result) {
        if (!result.isSuccessful()) {
            return failure(result);
        }
        return new Response(200, Map.of("message", result.getMessage()));
    }

    public Response renderFailure(String message, LessonOperationResult.FailureType failureType) {
        return failure(LessonOperationResult.failure(failureType, message));
    }

    private Response renderLesson(LessonOperationResult<Lesson> result, int successCode) {
        if (!result.isSuccessful()) {
            return failure(result);
        }
        return new Response(successCode, Map.of(
                "message", result.getMessage(),
                "lesson", result.getData()));
    }

    private Response failure(LessonOperationResult<?> result) {
        int status = switch (result.getFailureType()) {
            case VALIDATION -> 400;
            case NOT_FOUND -> 404;
            case COURSE_UNAVAILABLE -> 409;
            case PERSISTENCE -> 500;
        };
        return new Response(status, Map.of("message", result.getMessage()));
    }

    public record Response(int statusCode, Object body) {
    }
}
