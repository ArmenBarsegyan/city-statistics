package citystats.ui;

import citystats.model.AnalysisResult;
import citystats.parser.AddressParseException;
import citystats.service.FileAnalyzer;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Консольный интерфейс: запрашивает путь к файлу
 * и выводит результат. Работает, пока пользователь
 * не введёт команду выхода или не закроет ввод (Ctrl+D).
 */
public class ConsoleUI {
    private static final String EXIT_COMMAND = "exit";
    private static final String PROMPT =
            "\nВведите путь к файлу .csv или .xml\n"
                    + "(" + EXIT_COMMAND + " или Ctrl+D для выхода): ";
    private static final String OUT_OF_MEMORY_TEXT =
            "Не хватило памяти. Запустите с параметром -Xmx2g или больше.";

    private final Scanner scanner = new Scanner(System.in);
    private final FileAnalyzer analyzer;
    private final ResultPrinter printer;

    /**
     * Создаёт консольный интерфейс.
     *
     * @param analyzer обрабатывает выбранный файл
     * @param printer  форматирует результат для вывода
     */
    public ConsoleUI(FileAnalyzer analyzer, ResultPrinter printer) {
        this.analyzer = analyzer;
        this.printer = printer;
    }

    /**
     * Запускает цикл «запрос пути, обработка, вывод»
     * до команды выхода.
     */
    public void run() {
        while (true) {
            System.out.print(PROMPT);
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase(EXIT_COMMAND)) {
                break;
            }
            if (input.isEmpty()) {
                System.out.println("Путь не может быть пустым.");
                continue;
            }
            process(input);
        }
        System.out.println("Работа завершена.");
    }

    private void process(String input) {
        try {
            Path path = Path.of(removeQuotes(input));
            AnalysisResult result = analyzer.analyze(path);
            System.out.print(printer.format(result));
        } catch (InvalidPathException e) {
            System.out.println("Некорректный путь: " + input);
        } catch (AddressParseException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (OutOfMemoryError e) {
            System.out.println(OUT_OF_MEMORY_TEXT);
        } catch (RuntimeException e) {
            System.out.println("Непредвиденная ошибка: " + e);
        }
    }

    private String removeQuotes(String path) {
        if (path.length() >= 2 && path.startsWith("\"") && path.endsWith("\"")) {
            return path.substring(1, path.length() - 1);
        }
        return path;
    }
}