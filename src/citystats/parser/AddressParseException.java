package citystats.parser;

/**
 * Ошибка чтения файла-справочника.
 * Текст сообщения показывается пользователю.
 */
public class AddressParseException extends Exception {
    /**
     * Создаёт ошибку с описанием.
     *
     * @param message описание проблемы
     */
    public AddressParseException(String message) {
        super(message);
    }

    /**
     * Создаёт ошибку с описанием и исходной причиной.
     *
     * @param message описание проблемы
     * @param cause   исходное исключение
     */
    public AddressParseException(String message, Throwable cause) {
        super(message, cause);
    }
}