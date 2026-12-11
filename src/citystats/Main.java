package citystats;

import citystats.parser.AddressParserFactory;
import citystats.service.FileAnalyzer;
import citystats.ui.ConsoleUI;
import citystats.ui.ResultPrinter;

/**
 * Точка входа: собирает части программы
 * и запускает консольный интерфейс.
 */
public class Main {
    /**
     * Запускает программу.
     *
     * @param args аргументы командной строки, не используются
     */
    public static void main(String[] args) {
        FileAnalyzer analyzer = new FileAnalyzer(new AddressParserFactory());
        new ConsoleUI(analyzer, new ResultPrinter()).run();
    }
}