package academy.DTO;

import java.time.OffsetDateTime;

/**
 * Класс, который хранит распарсенный Nginx лог.
 *
 * @param ip ip-адрес запроса
 * @param dateTime дата и время запроса
 * @param method http-метод запроса
 * @param resource запрошенный ресурс
 * @param protocol версия протокола
 * @param status статус ответа
 * @param size размер ответа
 * @param userAgent машина клиента
 */
public record NginxLog(
        String ip,
        OffsetDateTime dateTime,
        String method,
        String resource,
        String protocol,
        int status,
        int size,
        String userAgent) {}
