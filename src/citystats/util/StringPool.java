package citystats.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Хранит по одному экземпляру каждой строки.
 * Названия городов и улиц повторяются миллионы раз,
 * поэтому общие экземпляры экономят память.
 */
public class StringPool {
    private final Map<String, String> pool = new HashMap<>();

    /**
     * Возвращает общий экземпляр строки, равной переданной.
     *
     * @param value исходная строка
     * @return ранее сохранённая равная строка
     *         или сама переданная строка
     */
    public String get(String value) {
        String existing = pool.putIfAbsent(value, value);
        if (existing == null) {
            return value;
        }
        return existing;
    }
}