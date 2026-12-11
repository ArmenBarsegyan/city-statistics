package citystats.model;

import java.util.Map;

/**
 * Итог обработки файла.
 *
 * @param duplicates    повторяющиеся адреса и число повторов
 * @param floorsByCity  для каждого города число зданий с 1-5 этажами
 * @param elapsedMillis время обработки в миллисекундах
 */
public record AnalysisResult(
        Map<Address, Integer> duplicates,
        Map<String, int[]> floorsByCity,
        long elapsedMillis) {
}