package walkbot.bot;

public class StartCommand implements Command {

    private static final String GREETING = Markup.bold("Привет!") + " Я подскажу, когда лучше выйти на прогулку: "
            + "смотрю почасовой прогноз и выбираю самое комфортное время.\n"
            + "Начните с выбора города: " + Markup.code("/city Екатеринбург") + "\n\n";

    private final HelpCommand help;

    public StartCommand(HelpCommand help) {
        this.help = help;
    }

    @Override
    public String name() {
        return "start";
    }

    @Override
    public String description() {
        return "приветствие";
    }

    @Override
    public String execute(long chatId, String argument) {
        return GREETING + help.execute(chatId, argument);
    }
}
