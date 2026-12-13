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
import walkbot.config.Environment;
import walkbot.console.ConsoleChat;
import walkbot.service.ChatSettings;
import walkbot.service.WalkPlanner;
import walkbot.service.WeatherService;
import walkbot.telegram.ProxySettings;
import walkbot.telegram.TelegramApiException;
import walkbot.telegram.TelegramBot;
import walkbot.telegram.TelegramClient;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Path ENV_FILE = Path.of(".env");
    private static final String TOKEN_VARIABLE = "TELEGRAM_BOT_TOKEN";
    private static final String PROXY_VARIABLE = "PROXY_URL";

    public static void main(String[] args) {
        try {
            Environment environment = Environment.load(ENV_FILE);
            environment.get(TOKEN_VARIABLE).ifPresentOrElse(
                    token -> runInTelegram(token, environment.get(PROXY_VARIABLE)),
                    Main::runInConsole);
        } catch (IllegalArgumentException | IllegalStateException | TelegramApiException e) {
            System.err.println("Не удалось запустить бота: " + e.getMessage());
        }
    }

    private static void runInConsole() {
        System.out.println("Переменная " + TOKEN_VARIABLE + " не задана, бот запускается в консоли");
        new ConsoleChat(createDispatcher(), new Scanner(System.in)).run();
    }

    private static void runInTelegram(String token, Optional<String> proxyUrl) {
        // прокси разбираем до создания http-клиентов, см. ProxySettings
        Optional<ProxySettings> proxy = proxyUrl.map(ProxySettings::parse);
        proxy.ifPresent(settings -> System.out.println("Запросы к Telegram идут через прокси " + settings));
        new TelegramBot(new TelegramClient(token, proxy), createDispatcher()).run();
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
