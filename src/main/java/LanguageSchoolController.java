public class LanguageSchoolController {
    private final Course course;
    private final LanguageSchoolWebView webView;

    public LanguageSchoolController(Course course, LanguageSchoolWebView webView) {
        this.course = course;
        this.webView = webView;
    }

    public LanguageSchoolWebView.Response getLessons() {
        if (course == null) {
            return webView.renderFailure("Не вдалося прочитати заняття.", LessonOperationResult.FailureType.PERSISTENCE);
        }
        return webView.renderRead(course.readLessons());
    }

    public LanguageSchoolWebView.Response addLesson(Integer id, String topic) {
        Lesson lesson = createLesson(id, topic);
        if (lesson == null) {
            return webView.renderFailure("Потрібні додатний id і непорожня тема.", LessonOperationResult.FailureType.VALIDATION);
        }
        if (course == null) {
            return webView.renderFailure("Зміна заборонена: курс не створено.",
                    LessonOperationResult.FailureType.COURSE_UNAVAILABLE);
        }
        return webView.renderAdded(course.addLesson(lesson));
    }

    public LanguageSchoolWebView.Response updateLesson(Integer routeId, Integer bodyId, String topic) {
        if (routeId == null) {
            return webView.renderFailure("Ідентифікатор у маршруті має бути додатним числом.",
                    LessonOperationResult.FailureType.VALIDATION);
        }
        Lesson lesson = createLesson(bodyId, topic);
        if (lesson == null) {
            return webView.renderFailure("Потрібні додатний id і непорожня тема.",
                    LessonOperationResult.FailureType.VALIDATION);
        }
        if (course == null) {
            return webView.renderFailure("Зміна заборонена: курс не створено.",
                    LessonOperationResult.FailureType.COURSE_UNAVAILABLE);
        }
        return webView.renderUpdated(course.updateLesson(routeId, lesson));
    }

    public LanguageSchoolWebView.Response deleteLesson(Integer id) {
        if (id == null || id <= 0) {
            return webView.renderFailure("Ідентифікатор заняття має бути додатним числом.",
                    LessonOperationResult.FailureType.VALIDATION);
        }
        if (course == null) {
            return webView.renderFailure("Зміна заборонена: курс не створено.",
                    LessonOperationResult.FailureType.COURSE_UNAVAILABLE);
        }
        return webView.renderDeleted(course.deleteLesson(id));
    }

    private Lesson createLesson(Integer id, String topic) {
        if (id == null || topic == null) {
            return null;
        }
        try {
            return new Lesson(id, topic);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
