package citystats.parser;

import citystats.model.Address;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Общий контракт для чтения файла-справочника.
 * Каждая прочитанная запись сразу передаётся потребителю,
 * весь файл в памяти не хранится.
 */
public interface AddressParser {
    /**
     * Читает файл и передаёт каждый адрес потребителю.
     *
     * @param file     путь к файлу
     * @param consumer получатель прочитанных адресов
     * @throws AddressParseException если файл нельзя прочитать или он повреждён
     */
    void parse(Path file, Consumer<Address> consumer) throws AddressParseException;
}