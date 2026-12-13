package walkbot.bot;

import walkbot.api.WeatherApiException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CommandDispatcher {

    private static final String COMMAND_PREFIX = "/";
    private static final String BOT_MENTION_SEPARATOR = "@";

    private final Map<String, Command> commandsByKeyword = new HashMap<>();
    private final List<String> buttonLabels = new ArrayList<>();

    public CommandDispatcher(List<Command> commands) {
        for (Command command : commands) {
            register(COMMAND_PREFIX + command.name(), command);
            command.buttonLabel().ifPresent(label -> {
                register(label, command);
                buttonLabels.add(label);
            });
        }
    }

    public String handle(long chatId, String text) {
        if (text == null || text.isBlank()) {
            return "Я понимаю только текстовые команды. Список команд: /help";
        }
        String[] parts = text.strip().split("\\s+", 2);
        String argument = parts.length > 1 ? parts[1] : "";
        Command command = commandsByKeyword.get(normalize(parts[0]));
        if (command == null) {
            return "Не знаю такой команды. Список команд: /help";
        }
        try {
            return command.execute(chatId, argument);
        } catch (IllegalArgumentException | IllegalStateException | WeatherApiException e) {
            return Markup.escape(e.getMessage());
        }
    }

    public List<String> buttonLabels() {
        return List.copyOf(buttonLabels);
    }

    private void register(String keyword, Command command) {
        if (commandsByKeyword.put(normalize(keyword), command) != null) {
            throw new IllegalArgumentException("Команда «" + keyword + "» зарегистрирована дважды");
        }
    }

    // в групповых чатах telegram присылает команды вида /walk@имя_бота
    private String normalize(String keyword) {
        int mention = keyword.indexOf(BOT_MENTION_SEPARATOR);
        String withoutMention = mention > 0 ? keyword.substring(0, mention) : keyword;
        return withoutMention.toLowerCase(Locale.ROOT);
    }
}
