public class Lesson {
    private final String topic;
    private VideoConferenceService videoConferenceService;

    public Lesson(VideoConferenceService videoConferenceService) {
        this("Заняття", videoConferenceService);
    }

    public Lesson(String topic, VideoConferenceService videoConferenceService) {
        if (topic == null || topic.trim().isEmpty()) {
            throw new IllegalArgumentException("Тема заняття не може бути порожньою.");
        }
        this.topic = topic;
        this.videoConferenceService = videoConferenceService;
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
