package academy.DTO;

/**
 * Класс, который хранит статистику по размерам ответов.
 *
 * @param average средний размер ответа от сервера
 * @param max максимальный размер ответа от сервера
 * @param p95 95% перцентиль размера ответа от сервера
 */
public record ResponseSizeInBytes(double average, double max, double p95) {}
