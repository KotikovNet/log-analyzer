package academy.DTO;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Класс, который хранит собранную статистику для вывода в json формате.
 *
 * @param files обработанные файлы без полного пути
 * @param totalRequestsCount общее количество запросов
 * @param responseSizeInBytes средний, максимальный и 95% перцентиль размер ответа от сервера
 * @param resources часто запрашиваемые ресурсы
 * @param responseCodes встречаемые коды ответа
 * @param requestsPerDate распределение запросов по датам
 * @param uniqueProtocols уникальные используемые протоколы
 */
public record JsonLogStats(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeInBytes responseSizeInBytes,
        List<ResourceStat> resources,
        List<ResponseCodeStat> responseCodes,
        List<RequestPerDate> requestsPerDate,
        Set<String> uniqueProtocols)
        implements StatsView {
    public static JsonLogStats of(List<String> files, LogStats stats) {
        return new JsonLogStats(
                files.stream()
                        .map(Path::of)
                        .map(Path::getFileName)
                        .map(Path::toString)
                        .toList(),
                stats.totalRequestsCount(),
                stats.responseSizeInBytes(),
                stats.resources(),
                stats.responseCodes(),
                stats.requestsPerDate(),
                stats.uniqueProtocols());
    }

    @Override
    public String fromDate() {
        return "";
    }

    @Override
    public String toDate() {
        return "";
    }
}
