package walkbot;

import walkbot.api.OpenMeteoClient;
import walkbot.api.OpenMeteoParser;
import walkbot.bot.AirCommand;
import walkbot.bot.CityCommand;
import walkbot.bot.Command;
import walkbot.bot.CommandDispatcher;
import walkbot.bot.HelpCommand;
import walkbot.bot.NowCommand;
import walkbot.bot.StartCommand;
import walkbot.bot.WalkCommand;
import walkbot.bot.WeatherFormatter;
import walkbot.bot.WeekCommand;
import walkbot.console.ConsoleChat;
import walkbot.service.ChatSettings;
import walkbot.service.WalkPlanner;
import walkbot.service.WeatherService;
import walkbot.telegram.TelegramApiException;
import walkbot.telegram.TelegramBot;
import walkbot.telegram.TelegramClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String TOKEN_VARIABLE = "TELEGRAM_BOT_TOKEN";

    public static void main(String[] args) {
        CommandDispatcher dispatcher = createDispatcher();
        String token = System.getenv(TOKEN_VARIABLE);
        if (token == null || token.isBlank()) {
            System.out.println("Переменная " + TOKEN_VARIABLE + " не задана, бот запускается в консоли");
            new ConsoleChat(dispatcher, new Scanner(System.in)).run();
            return;
        }
        try {
            new TelegramBot(new TelegramClient(token), dispatcher).run();
        } catch (TelegramApiException e) {
            System.err.println("Не удалось запустить бота: " + e.getMessage());
        }
    }

    private static CommandDispatcher createDispatcher() {
        WeatherService weatherService = new WeatherService(new OpenMeteoClient(), new OpenMeteoParser(),
                new WalkPlanner());
        ChatSettings settings = new ChatSettings();
        WeatherFormatter formatter = new WeatherFormatter();
        List<Command> commands = new ArrayList<>(List.of(
                new CityCommand(weatherService, settings),
                new NowCommand(weatherService, settings, formatter),
                new WalkCommand(weatherService, settings, formatter),
                new WeekCommand(weatherService, settings, formatter),
                new AirCommand(weatherService, settings, formatter)
        ));
        HelpCommand help = new HelpCommand(commands);
        commands.add(help);
        commands.add(new StartCommand(help));
        return new CommandDispatcher(commands);
    }
}
