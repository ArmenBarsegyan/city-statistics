package citystats.service;

import citystats.model.Address;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Считает статистику по мере поступления записей:
 * находит повторяющиеся адреса и считает здания
 * по этажности в каждом городе.
 * Если адрес повторяется в файле, это одно и то же здание,
 * поэтому в этажности оно учитывается только один раз.
 */
public class StatisticsCollector implements Consumer<Address> {
    /** Наименьшая этажность, которая попадает в статистику. */
    public static final int MIN_FLOOR = 1;
    /** Наибольшая этажность, которая попадает в статистику. */
    public static final int MAX_FLOOR = 5;

    private static final int FIRST_OCCURRENCE = 1;

    private final Map<Address, Integer> occurrencesByAddress = new HashMap<>();
    private final Map<String, int[]> floorsByCity = new HashMap<>();

    @Override
    public void accept(Address address) {
        int occurrences = occurrencesByAddress.merge(address, 1, Integer::sum);
        if (isFirstOccurrence(occurrences)) {
            countFloor(address);
        }
    }

    /**
     * Возвращает адреса, которые встретились больше одного раза.
     *
     * @return адреса и число повторов, чаще повторяющиеся идут первыми
     */
    public Map<Address, Integer> getDuplicates() {
        Map<Address, Integer> duplicates = new LinkedHashMap<>();
        occurrencesByAddress.entrySet().stream()
                .filter(entry -> entry.getValue() > FIRST_OCCURRENCE)
                .sorted(Map.Entry.<Address, Integer>comparingByValue().reversed())
                .forEach(entry -> duplicates.put(entry.getKey(), entry.getValue()));
        return duplicates;
    }

    /**
     * Возвращает число зданий по этажности для каждого города.
     *
     * @return города в алфавитном порядке; в массиве
     *         индекс 0 означает здания с MIN_FLOOR этажами
     */
    public Map<String, int[]> getFloorsByCity() {
        return new TreeMap<>(floorsByCity);
    }

    /**
     * Адрес встретился впервые. Только первая запись
     * попадает в статистику этажности, повторы
     * того же адреса пропускаются.
     */
    private boolean isFirstOccurrence(int occurrences) {
        return occurrences == FIRST_OCCURRENCE;
    }

    private void countFloor(Address address) {
        int[] floors = floorsByCity.computeIfAbsent(address.city(), city -> new int[MAX_FLOOR]);
        if (address.floor() >= MIN_FLOOR && address.floor() <= MAX_FLOOR) {
            floors[address.floor() - MIN_FLOOR]++;
        }
    }
}