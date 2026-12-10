package walkbot.telegram;

public record ChatMessage(long chatId, String text) {

    public ChatMessage {
        if (text == null) {
            throw new IllegalArgumentException("Текст сообщения не может быть null");
        }
    }
}
