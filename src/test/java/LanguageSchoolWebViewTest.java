import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class LanguageSchoolWebViewTest {
    private final LanguageSchoolWebView webView = new LanguageSchoolWebView();

    @Test
    void rendersEmptyAndPopulatedLessonLists() {
        assertEquals(200, webView.renderRead(LessonOperationResult.success(List.of(), "")).statusCode());
        Object body = webView.renderRead(
                LessonOperationResult.success(List.of(new Lesson(1, "Тема")), "")).body();
        assertTrue(body instanceof Map<?, ?>);
        Map<?, ?> responseBody = (Map<?, ?>) body;
        assertEquals(1, ((List<?>) responseBody.get("lessons")).size());
        Lesson lesson = (Lesson) ((List<?>) responseBody.get("lessons")).get(0);
        assertEquals(1, lesson.getId());
        assertEquals("Тема", lesson.getTopic());
    }

    @Test
    void mapsDomainFailuresToHttpStatusesOnlyInTheView() {
        assertEquals(400, webView.renderFailure("Некоректні дані.",
                LessonOperationResult.FailureType.VALIDATION).statusCode());
        assertEquals(404, webView.renderFailure("Не знайдено.",
                LessonOperationResult.FailureType.NOT_FOUND).statusCode());
        assertEquals(409, webView.renderFailure("Курс відсутній.",
                LessonOperationResult.FailureType.COURSE_UNAVAILABLE).statusCode());
        assertEquals(500, webView.renderFailure("Помилка сховища.",
                LessonOperationResult.FailureType.PERSISTENCE).statusCode());
    }
}
