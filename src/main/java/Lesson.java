public class Lesson {
    private final int id;
    private final String topic;
    private VideoConferenceService videoConferenceService;

    public Lesson(VideoConferenceService videoConferenceService) {
        this(1, "Заняття", videoConferenceService);
    }

    public Lesson(String topic, VideoConferenceService videoConferenceService) {
        this(1, topic, videoConferenceService);
    }

    public Lesson(int id, String topic) {
        this(id, topic, null);
    }

    public Lesson(int id, String topic, VideoConferenceService videoConferenceService) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ідентифікатор заняття має бути додатним числом.");
        }
        if (topic == null || topic.trim().isEmpty()) {
            throw new IllegalArgumentException("Тема заняття не може бути порожньою.");
        }
        this.id = id;
        this.topic = topic;
        this.videoConferenceService = videoConferenceService;
    }

    public int getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public void setVideoConferenceService(VideoConferenceService videoConferenceService) {
        this.videoConferenceService = videoConferenceService;
    }

    public void conduct() {
        System.out.println("Тема заняття: " + topic + ".");
        if (videoConferenceService == null) {
            System.out.println("Неможливо розпочати відеозустріч: сервіс не призначено.");
            return;
        }
        videoConferenceService.startConference("Початок заняття");
    }
}
