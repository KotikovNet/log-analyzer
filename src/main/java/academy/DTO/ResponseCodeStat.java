package academy.DTO;

/**
 * Класс, который хранит статистику по кодам ответа.
 *
 * @param code код ответа
 * @param totalResponsesCount количество ответов с данным кодом
 */
public record ResponseCodeStat(int code, long totalResponsesCount) {}
