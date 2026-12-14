public class VideoConferenceService {
    public void startConference() {
        System.out.println("Розпочато відеозустріч.");
    }

    public void startConference(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Повідомлення про відеозустріч не може бути порожнім.");
        }
        System.out.println("Розпочато відеозустріч: " + message + ".");
    }
}
