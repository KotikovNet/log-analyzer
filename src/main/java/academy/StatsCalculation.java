package academy;

import academy.DTO.LogStats;
import academy.DTO.NginxLog;
import academy.DTO.RequestPerDate;
import academy.DTO.ResourceStat;
import academy.DTO.ResponseCodeStat;
import academy.DTO.ResponseSizeInBytes;
import com.tdunning.math.stats.TDigest;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.LongSummaryStatistics;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Класс для вычисления статистики на основании данных из логов. */
public class StatsCalculation {

    private static final Logger LOGGER = LogManager.getLogger(StatsCalculation.class);

    /**
     * Вычисляет статистику по потоку логов в виде {@link NginxLog}.
     *
     * @param logs поток объектов {@link NginxLog}
     * @return объект {@link LogStats} с собранной статистикой
     */
    public LogStats calculation(Stream<NginxLog> logs) {

        LongSummaryStatistics sizeStats = new LongSummaryStatistics();
        Map<Integer, Long> codeCount = new HashMap<>();
        Map<String, Long> resourceCount = new HashMap<>();
        Map<LocalDate, Long> dateCount = new HashMap<>();
        Set<String> uniqueProtocols = new HashSet<>();

        TDigest td = TDigest.createDigest(100.0);

        logs.forEach(log -> {
            int size = log.size();
            sizeStats.accept(size);
            td.add(size);

            codeCount.merge(log.status(), 1L, Long::sum);

            resourceCount.merge(log.resource(), 1L, Long::sum);

            LocalDate day = log.dateTime().toLocalDate();
            dateCount.merge(day, 1L, Long::sum);

            uniqueProtocols.add(log.protocol());
        });

        long total = sizeStats.getCount();
        double avgSize;
        int maxSize;
        double p95;

        if (total == 0) {
            avgSize = 0.0;
            maxSize = 0;
            p95 = 0.0;
        } else {
            avgSize = round2(sizeStats.getAverage());
            maxSize = (int) sizeStats.getMax();
            p95 = round2(td.quantile(0.95));
        }

        ResponseSizeInBytes responseSizeInBytes = new ResponseSizeInBytes(avgSize, maxSize, p95);

        List<ResourceStat> resources = resourceCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> new ResourceStat(e.getKey(), e.getValue()))
                .toList();

        List<ResponseCodeStat> responseCodes = codeCount.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(e -> new ResponseCodeStat(e.getKey(), e.getValue()))
                .toList();

        List<RequestPerDate> requestsPerDate = new ArrayList<>();

        if (total > 0) {
            dateCount.forEach((date, count) -> {
                double percent = round2(count * 100.0 / total);
                String weekday = date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                requestsPerDate.add(new RequestPerDate(date.toString(), weekday, count, percent));
            });
        }

        LOGGER.info("Finish calculation stats");

        return new LogStats(total, responseSizeInBytes, resources, responseCodes, requestsPerDate, uniqueProtocols);
    }

    /**
     * Округляет число до 2 знаков после запятой.
     *
     * @param value число для округления
     * @return округленное число
     */
    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
