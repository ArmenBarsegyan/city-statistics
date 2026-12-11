package citystats.parser;

import citystats.model.Address;
import citystats.util.StringPool;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Читает адреса из CSV-файла с разделителем «;».
 * Первая строка файла должна быть заголовком city;street;house;floor.
 */
public class CsvAddressParser implements AddressParser {
    private static final char DELIMITER = ';';
    private static final char QUOTE = '"';
    private static final char BOM = '\uFEFF';
    private static final String[] HEADER_COLUMNS = {"city", "street", "house", "floor"};
    private static final int COLUMN_COUNT = HEADER_COLUMNS.length;
    private static final int CITY_COLUMN = 0;
    private static final int STREET_COLUMN = 1;
    private static final int HOUSE_COLUMN = 2;
    private static final int FLOOR_COLUMN = 3;
    private static final int HEADER_LINE_NUMBER = 1;

    @Override
    public void parse(Path file, Consumer<Address> consumer) throws AddressParseException {
        StringPool pool = new StringPool();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            checkHeader(reader.readLine());
            int lineNumber = HEADER_LINE_NUMBER;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    consumer.accept(toAddress(line, lineNumber, pool));
                }
            }
        } catch (IOException e) {
            throw new AddressParseException(
                    "Не удалось прочитать CSV-файл: " + e.getMessage(), e);
        }
    }

    /**
     * Проверяет, что первая строка действительно заголовок,
     * а не данные: иначе первая запись файла была бы потеряна.
     */
    private void checkHeader(String firstLine) throws AddressParseException {
        if (firstLine == null) {
            throw new AddressParseException("CSV-файл пуст");
        }
        String header = firstLine;
        if (!header.isEmpty() && header.charAt(0) == BOM) {
            header = header.substring(1);
        }
        String[] columns;
        try {
            columns = split(header, HEADER_LINE_NUMBER);
        } catch (AddressParseException e) {
            throw wrongHeader();
        }
        for (int i = 0; i < COLUMN_COUNT; i++) {
            if (!HEADER_COLUMNS[i].equalsIgnoreCase(columns[i].trim())) {
                throw wrongHeader();
            }
        }
    }

    private AddressParseException wrongHeader() {
        return new AddressParseException(
                "В первой строке ожидался заголовок: "
                        + String.join(";", HEADER_COLUMNS));
    }

    private Address toAddress(String line, int lineNumber, StringPool pool)
            throws AddressParseException {
        String[] fields = split(line, lineNumber);
        try {
            String city = pool.get(fields[CITY_COLUMN]);
            String street = pool.get(fields[STREET_COLUMN]);
            int house = Integer.parseInt(fields[HOUSE_COLUMN].trim());
            int floor = Integer.parseInt(fields[FLOOR_COLUMN].trim());
            return new Address(city, street, house, floor);
        } catch (NumberFormatException e) {
            throw new AddressParseException(
                    "Строка " + lineNumber + ": дом и этаж должны быть числами", e);
        }
    }

    private String[] split(String line, int lineNumber) throws AddressParseException {
        String[] fields = new String[COLUMN_COUNT];
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        int count = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == QUOTE) {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == QUOTE) {
                    current.append(QUOTE);
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == DELIMITER && !inQuotes) {
                if (count >= COLUMN_COUNT - 1) {
                    throw wrongColumnCount(lineNumber);
                }
                fields[count++] = current.toString();
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (count != COLUMN_COUNT - 1) {
            throw wrongColumnCount(lineNumber);
        }
        fields[count] = current.toString();
        return fields;
    }

    private AddressParseException wrongColumnCount(int lineNumber) {
        return new AddressParseException(
                "Строка " + lineNumber + ": ожидалось " + COLUMN_COUNT + " столбца");
    }
}