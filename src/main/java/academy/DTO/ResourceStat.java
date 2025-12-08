package academy.DTO;

/**
 * Класс, который хранит статистику по отдельному ресурсу.
 *
 * @param resource адрес ресурса
 * @param totalRequestsCount количество запросов к ресурсу
 */
public record ResourceStat(String resource, long totalRequestsCount) {}
