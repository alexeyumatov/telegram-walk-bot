package walkbot.telegram;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TelegramClient {

    private static final String API_URL = "https://api.telegram.org/bot%s/%s";
    private static final int POLLING_TIMEOUT_SECONDS = 30;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    // запрос long polling висит до POLLING_TIMEOUT_SECONDS, поэтому общий таймаут берём с запасом
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(POLLING_TIMEOUT_SECONDS + 10);
    private static final int BUTTONS_PER_ROW = 2;
    private static final String PARSE_MODE = "HTML";
    private static final int HTTP_PROXY_AUTH_REQUIRED = 407;

    private final String token;
    private final Gson gson = new Gson();
    private final Optional<ProxySettings> proxy;
    private final HttpClient httpClient;

    public TelegramClient(String token, Optional<ProxySettings> proxy) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Токен бота не задан");
        }
        this.token = token.strip();
        this.proxy = proxy;
        HttpClient.Builder builder = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT);
        proxy.ifPresent(settings -> settings.applyTo(builder));
        this.httpClient = builder.build();
    }

    public String botUsername() {
        Type type = new TypeToken<ApiResponse<BotUser>>() { }.getType();
        ApiResponse<BotUser> response = call("getMe", "{}", type);
        return response.result().username();
    }

    public List<Update> getUpdates(long offset) {
        String body = gson.toJson(new GetUpdatesRequest(offset, POLLING_TIMEOUT_SECONDS, List.of("message")));
        Type type = new TypeToken<ApiResponse<List<RawUpdate>>>() { }.getType();
        ApiResponse<List<RawUpdate>> response = call("getUpdates", body, type);
        List<Update> updates = new ArrayList<>();
        for (RawUpdate raw : response.result()) {
            updates.add(new Update(raw.updateId(), toChatMessage(raw.message())));
        }
        return List.copyOf(updates);
    }

    public void sendMessage(long chatId, String text, List<String> buttons) {
        SendMessageRequest request = new SendMessageRequest(chatId, text, PARSE_MODE,
                new Keyboard(toRows(buttons), true));
        Type type = new TypeToken<ApiResponse<Object>>() { }.getType();
        call("sendMessage", gson.toJson(request), type);
    }

    // стикеры, фото и прочее приходят без текста, отвечаем на них как на пустое сообщение
    private Optional<ChatMessage> toChatMessage(RawMessage message) {
        if (message == null || message.chat() == null) {
            return Optional.empty();
        }
        String text = message.text() == null ? "" : message.text();
        return Optional.of(new ChatMessage(message.chat().id(), text));
    }

    private List<List<Button>> toRows(List<String> labels) {
        List<List<Button>> rows = new ArrayList<>();
        for (int i = 0; i < labels.size(); i += BUTTONS_PER_ROW) {
            List<Button> row = new ArrayList<>();
            for (String label : labels.subList(i, Math.min(i + BUTTONS_PER_ROW, labels.size()))) {
                row.add(new Button(label));
            }
            rows.add(row);
        }
        return rows;
    }

    private <T> ApiResponse<T> call(String method, String jsonBody, Type responseType) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(String.format(API_URL, token, method)))
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));
        proxy.ifPresent(settings -> settings.applyTo(request));
        HttpResponse<String> httpResponse = send(request.build());
        if (httpResponse.statusCode() == HTTP_PROXY_AUTH_REQUIRED) {
            throw new TelegramApiException("Прокси не принял логин или пароль, проверьте PROXY_URL");
        }
        ApiResponse<T> response = parse(httpResponse.body(), responseType);
        if (!response.ok()) {
            throw new TelegramApiException("Telegram отклонил запрос " + method + ": " + response.description());
        }
        if (response.result() == null) {
            throw new TelegramApiException("Telegram прислал пустой ответ на " + method);
        }
        return response;
    }

    private <T> ApiResponse<T> parse(String body, Type responseType) {
        try {
            ApiResponse<T> response = gson.fromJson(body, responseType);
            if (response == null) {
                throw new TelegramApiException("Telegram прислал пустой ответ");
            }
            return response;
        } catch (JsonParseException e) {
            throw new TelegramApiException("Не удалось разобрать ответ Telegram", e);
        }
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new TelegramApiException("Не удалось связаться с Telegram", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TelegramApiException("Запрос к Telegram прерван", e);
        }
    }

    private record ApiResponse<T>(boolean ok, T result, String description) {
    }

    private record BotUser(String username) {
    }

    private record RawUpdate(@SerializedName("update_id") long updateId, RawMessage message) {
    }

    private record RawMessage(Chat chat, String text) {
    }

    private record Chat(long id) {
    }

    private record GetUpdatesRequest(long offset, int timeout,
                                     @SerializedName("allowed_updates") List<String> allowedUpdates) {
    }

    private record SendMessageRequest(@SerializedName("chat_id") long chatId, String text,
                                      @SerializedName("parse_mode") String parseMode,
                                      @SerializedName("reply_markup") Keyboard replyMarkup) {
    }

    private record Keyboard(List<List<Button>> keyboard,
                            @SerializedName("resize_keyboard") boolean resizeKeyboard) {
    }

    private record Button(String text) {
    }
}
