package walkbot.bot;

import java.util.Optional;

public interface Command {

    String name();

    String description();

    String execute(long chatId, String argument);

    default Optional<String> buttonLabel() {
        return Optional.empty();
    }
}
