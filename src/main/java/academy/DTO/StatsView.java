package academy.DTO;

import java.util.List;
import java.util.Set;

/** Интерфейс для представления общего вида статистики по логам. */
public interface StatsView {
    List<String> files();

    long totalRequestsCount();

    ResponseSizeInBytes responseSizeInBytes();

    List<ResourceStat> resources();

    List<ResponseCodeStat> responseCodes();

    List<RequestPerDate> requestsPerDate();

    Set<String> uniqueProtocols();

    String fromDate();

    String toDate();
}
