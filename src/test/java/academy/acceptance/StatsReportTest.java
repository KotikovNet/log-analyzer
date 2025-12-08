package academy.acceptance;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.DTO.ArgumentsDTO;
import academy.DTO.JsonLogStats;
import academy.DTO.LogStats;
import academy.DTO.RequestPerDate;
import academy.DTO.ResourceStat;
import academy.DTO.ResponseCodeStat;
import academy.DTO.ResponseSizeInBytes;
import academy.StatsReport;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsReportTest {

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() throws Exception {

        Path tempFile = Files.createTempFile("out", ".json");

        ArgumentsDTO args = new ArgumentsDTO("access.log", "json", tempFile.toString(), null, null);

        JsonLogStats stats = mockStats();
        StatsReport report = new StatsReport(stats);

        report.writeToFile(args);

        String content = Files.readString(tempFile);

        assertThat(content).contains("\"files\"");
        assertThat(content).contains("\"totalRequestsCount\"");
        assertThat(content).contains("\"responseSizeInBytes\"");
        assertThat(content).contains("\"resources\"");
        assertThat(content).contains("\"responseCodes\"");
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws Exception {
        Path tempFile = Files.createTempFile("out", ".md");

        ArgumentsDTO args = new ArgumentsDTO("access.log", "markdown", tempFile.toString(), null, null);

        JsonLogStats stats = mockStats();

        StatsReport report = new StatsReport(stats);

        report.writeToFile(args);

        String content = Files.readString(tempFile);

        assertThat(content).contains("Общая информация");
        assertThat(content).contains("Метрика");
        assertThat(content).contains("Значение");
        assertThat(content).contains("Файл(-ы)");
        assertThat(content).contains("Количество запросов");
    }

    //    @Test
    //    @DisplayName("Сохранение статистики в формате ADOC")
    //    void adocTest() {
    //        fail("Not implemented yet");
    //    }

    private JsonLogStats mockStats() {
        List<String> files = List.of("access.log");

        ResponseSizeInBytes size = new ResponseSizeInBytes(200.0, 500.0, 400.0);

        List<ResourceStat> resources =
                List.of(new ResourceStat("/index.html", 5L), new ResourceStat("/about.html", 3L));

        List<ResponseCodeStat> codes = List.of(new ResponseCodeStat(200, 7L), new ResponseCodeStat(404, 1L));

        List<RequestPerDate> perDate = List.of(new RequestPerDate("2015-05-17", "Sunday", 8L, 100.0));

        Set<String> protocols = Set.of("HTTP/1.1");

        LogStats core = new LogStats(8L, size, resources, codes, perDate, protocols);

        return JsonLogStats.of(files, core);
    }
}
