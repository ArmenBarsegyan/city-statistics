package citystats.model;

/**
 * Адрес здания из справочника.
 *
 * @param city   название города
 * @param street название улицы
 * @param house  номер дома
 * @param floor  количество этажей
 */
public record Address(String city, String street, int house, int floor) {
}