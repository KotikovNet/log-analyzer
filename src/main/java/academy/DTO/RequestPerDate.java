package academy.DTO;

/**
 * Класс, который хранит статистику за конкретную дату.
 *
 * @param date дата в формате {@code yyyy-mm-dd}
 * @param weekday день недели
 * @param totalRequestsCount общее количество запросов
 * @param totalRequestsPercentage распределение запросов по датам в процентом соотношении от общего числа
 */
public record RequestPerDate(String date, String weekday, long totalRequestsCount, double totalRequestsPercentage) {}
