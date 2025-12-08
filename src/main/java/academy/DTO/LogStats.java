package academy.DTO;

import java.util.List;
import java.util.Set;

/**
 * Класс, который хранит собранную статистику.
 *
 * @param totalRequestsCount общее количество запросов
 * @param responseSizeInBytes средний, максимальный и 95% перцентиль размер ответа от сервера
 * @param resources часто запрашиваемые ресурсы
 * @param responseCodes встречаемые коды ответа
 * @param requestsPerDate распределение запросов по датам
 * @param uniqueProtocols уникальные используемые протоколы
 */
public record LogStats(
        long totalRequestsCount,
        ResponseSizeInBytes responseSizeInBytes,
        List<ResourceStat> resources,
        List<ResponseCodeStat> responseCodes,
        List<RequestPerDate> requestsPerDate,
        Set<String> uniqueProtocols) {}
