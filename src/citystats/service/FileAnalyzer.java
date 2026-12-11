package citystats.service;

import citystats.model.AnalysisResult;
import citystats.parser.AddressParseException;
import citystats.parser.AddressParser;
import citystats.parser.AddressParserFactory;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Запускает обработку файла: выбирает парсер,
 * собирает статистику и замеряет время.
 */
public class FileAnalyzer {
    private static final long NANOS_IN_MILLI = 1_000_000L;

    private final AddressParserFactory parserFactory;

    /**
     * Создаёт анализатор.
     *
     * @param parserFactory фабрика, выбирающая парсер по формату файла
     */
    public FileAnalyzer(AddressParserFactory parserFactory) {
        this.parserFactory = parserFactory;
    }

    /**
     * Обрабатывает файл и возвращает статистику.
     *
     * @param file путь к файлу .csv или .xml
     * @return дубликаты, этажность по городам и время обработки
     * @throws AddressParseException если файла нет, формат не поддерживается
     *                               или данные неверны
     */
    public AnalysisResult analyze(Path file) throws AddressParseException {
        if (!Files.isRegularFile(file)) {
            throw new AddressParseException("Файл не найден: " + file);
        }
        long start = System.nanoTime();
        AddressParser parser = parserFactory.createFor(file);
        StatisticsCollector collector = new StatisticsCollector();
        parser.parse(file, collector);
        var duplicates = collector.getDuplicates();
        var floorsByCity = collector.getFloorsByCity();
        long elapsedMillis = (System.nanoTime() - start) / NANOS_IN_MILLI;
        return new AnalysisResult(duplicates, floorsByCity, elapsedMillis);
    }
}