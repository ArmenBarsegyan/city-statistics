package citystats.parser;

import java.nio.file.Path;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Выбирает парсер по расширению файла.
 * Новый формат добавляется одной строкой в таблицу PARSERS.
 */
public class AddressParserFactory {
    private static final Map<String, Supplier<AddressParser>> PARSERS = Map.of(
            "csv", CsvAddressParser::new,
            "xml", XmlAddressParser::new);

    /**
     * Создаёт парсер для указанного файла.
     *
     * @param file путь к файлу
     * @return парсер, подходящий по расширению
     * @throws AddressParseException если формат файла не поддерживается
     */
    public AddressParser createFor(Path file) throws AddressParseException {
        String name = file.getFileName().toString().toLowerCase();
        int dotIndex = name.lastIndexOf('.');
        String extension = "";
        if (dotIndex >= 0) {
            extension = name.substring(dotIndex + 1);
        }
        Supplier<AddressParser> supplier = PARSERS.get(extension);
        if (supplier == null) {
            throw new AddressParseException("Поддерживаются только файлы .csv и .xml");
        }
        return supplier.get();
    }
}