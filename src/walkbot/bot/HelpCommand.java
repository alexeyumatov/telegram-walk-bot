package walkbot.bot;

import java.util.List;

public class HelpCommand implements Command {

    private final List<Command> commands;

    public HelpCommand(List<Command> commands) {
        this.commands = List.copyOf(commands);
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String description() {
        return "список команд";
    }

    @Override
    public String execute(long chatId, String argument) {
        StringBuilder text = new StringBuilder(Markup.bold("Что я умею:")).append("\n");
        for (Command command : commands) {
            text.append("\n/").append(command.name()).append(" — ").append(command.description());
        }
        text.append("\n/").append(name()).append(" — ").append(description());
        return text.toString();
    }
}
