package academy.acceptance;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.CustomExceptions.InvalidArgumentException;
import academy.DTO.ArgumentsDTO;
import academy.DTO.LogStats;
import academy.DTO.NginxLog;
import academy.DTO.RequestPerDate;
import academy.DTO.ResponseCodeStat;
import academy.LogFileParsing;
import academy.StatsCalculation;
import java.io.IOException;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsCalculationTest {

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() {
        LogStats logStats = getLogStats();
        String date = "2015-05-17";

        assertThat(logStats.totalRequestsCount()).isEqualTo(5L);

        assertThat(logStats.responseSizeInBytes().average()).isEqualTo(196.0);
        assertThat(logStats.responseSizeInBytes().max()).isEqualTo(490.0);
        assertThat(logStats.responseSizeInBytes().p95()).isEqualTo(490.0);

        assertThat(logStats.resources().getFirst().totalRequestsCount()).isEqualTo(4);

        for (ResponseCodeStat s : logStats.responseCodes()) {
            if (s.code() == 304) {
                assertThat(s.totalResponsesCount()).isEqualTo(3L);
            }
        }

        for (RequestPerDate r : logStats.requestsPerDate()) {
            if (r.date().equals(date)) {
                assertThat(r.totalRequestsCount()).isEqualTo(3L);
            }
        }

        assertThat(logStats.uniqueProtocols()).isEqualTo(Set.of("HTTP/1.1"));
    }

    private LogStats getLogStats() {
        String logPath = "src/test/resources/validLogsTest.txt";

        ArgumentsDTO analyzerData = new ArgumentsDTO(logPath, "json", "out.json", null, null);

        LogFileParsing parser = new LogFileParsing();
        StatsCalculation statsCalculation = new StatsCalculation();
        LogStats logStats;

        try (Stream<NginxLog> logs = parser.parse(analyzerData)) {
            logStats = statsCalculation.calculation(logs);
        } catch (IOException | InvalidArgumentException e) {
            throw new RuntimeException(e);
        }

        return logStats;
    }
}
