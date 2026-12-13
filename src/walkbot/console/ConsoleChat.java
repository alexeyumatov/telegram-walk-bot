package walkbot.console;

import walkbot.bot.CommandDispatcher;
import walkbot.bot.Markup;

import java.util.Scanner;

public class ConsoleChat {

    private static final long CONSOLE_CHAT_ID = 0;
    private static final String EXIT_COMMAND = "выход";

    private final CommandDispatcher dispatcher;
    private final Scanner scanner;

    public ConsoleChat(CommandDispatcher dispatcher, Scanner scanner) {
        this.dispatcher = dispatcher;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("Консольный режим. Пишите команды как в Telegram, например /start");
        System.out.println("Кнопки: " + String.join(", ", dispatcher.buttonLabels()));
        System.out.println("Для выхода введите «" + EXIT_COMMAND + "»");
        while (true) {
            System.out.print("\n> ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String line = scanner.nextLine();
            if (line.strip().equalsIgnoreCase(EXIT_COMMAND)) {
                return;
            }
            System.out.println(Markup.toPlainText(dispatcher.handle(CONSOLE_CHAT_ID, line)));
        }
    }
}
