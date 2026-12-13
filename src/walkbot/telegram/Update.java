package walkbot.telegram;

import java.util.Optional;

public record Update(long id, Optional<ChatMessage> message) {
}
