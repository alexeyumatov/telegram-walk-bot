package walkbot.telegram;

import walkbot.bot.CommandDispatcher;

public class TelegramBot {

    private static final long RETRY_DELAY_MILLIS = 5_000;

    private final TelegramClient client;
    private final CommandDispatcher dispatcher;
    private long offset;

    public TelegramBot(TelegramClient client, CommandDispatcher dispatcher) {
        this.client = client;
        this.dispatcher = dispatcher;
    }

    public void run() {
        System.out.println("Бот @" + client.botUsername() + " запущен, для остановки нажмите Ctrl+C");
        while (!Thread.currentThread().isInterrupted()) {
            try {
                for (Update update : client.getUpdates(offset)) {
                    // сдвигаем offset до ответа, чтобы сообщение с ошибкой не обрабатывалось по кругу
                    offset = update.id() + 1;
                    update.message().ifPresent(this::reply);
                }
            } catch (TelegramApiException e) {
                System.err.println("Ошибка Telegram: " + e.getMessage() + ", повтор через несколько секунд");
                pause();
            }
        }
    }

    private void reply(ChatMessage message) {
        String answer = dispatcher.handle(message.chatId(), message.text());
        client.sendMessage(message.chatId(), answer, dispatcher.buttonLabels());
    }

    private void pause() {
        try {
            Thread.sleep(RETRY_DELAY_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
