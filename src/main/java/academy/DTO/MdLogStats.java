package academy.DTO;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Класс, который хранит собранную статистику для вывода в markdown формате.
 *
 * @param files обработанные файлы без полного пути
 * @param totalRequestsCount общее количество запросов
 * @param responseSizeInBytes средний, максимальный и 95% перцентиль размер ответа от сервера
 * @param resources часто запрашиваемые ресурсы
 * @param responseCodes встречаемые коды ответа
 * @param requestsPerDate распределение запросов по датам
 * @param uniqueProtocols уникальные используемые протоколы
 * @param fromDate начальная дата для указания временного диапазона
 * @param toDate конечная дата для указания временного диапазона
 */
public record MdLogStats(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeInBytes responseSizeInBytes,
        List<ResourceStat> resources,
        List<ResponseCodeStat> responseCodes,
        List<RequestPerDate> requestsPerDate,
        Set<String> uniqueProtocols,
        String fromDate,
        String toDate)
        implements StatsView {
    public static MdLogStats of(List<String> files, LogStats stats, ArgumentsDTO args) {
        return new MdLogStats(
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
                stats.uniqueProtocols(),
                args.fromDate(),
                args.toDate());
    }
}
