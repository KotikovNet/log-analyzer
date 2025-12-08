package academy.acceptance;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.CustomExceptions.InvalidArgumentException;
import academy.DTO.ArgumentsDTO;
import academy.DTO.NginxLog;
import academy.LogFileParsing;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LogFileParsingTest {

    private final LogFileParsing parser = new LogFileParsing();

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() {
        String logPath = "src/test/resources/validLogsTest.txt";

        ArgumentsDTO analyzerData = new ArgumentsDTO(logPath, "json", "out.json", null, null);

        try (Stream<NginxLog> logs = parser.parse(analyzerData)) {

            long count = logs.count();
            assertThat(count).isEqualTo(5);
        } catch (IOException | InvalidArgumentException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() {
        String remotePath =
                "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs";

        ArgumentsDTO analyzerData = new ArgumentsDTO(remotePath, "json", "out.json", null, null);

        try (Stream<NginxLog> logs = parser.parse(analyzerData)) {
            long count = logs.count();
            assertThat(count).isGreaterThan(10);
        } catch (IOException | InvalidArgumentException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() {
        String logPath = "src/test/resources/validLogsWDatesTest.txt";

        ArgumentsDTO analyzerData = new ArgumentsDTO(logPath, "json", "out.json", "2015-05-17", "2015-05-18");

        try (Stream<NginxLog> logs = parser.parse(analyzerData)) {
            long count = logs.count();
            assertThat(count).isEqualTo(3);
        } catch (IOException | InvalidArgumentException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() {
        String logPath = "src/test/resources/invalidLogsTest.txt";

        ArgumentsDTO analyzerData = new ArgumentsDTO(logPath, "json", "out.json", null, null);

        try (Stream<NginxLog> logs = parser.parse(analyzerData)) {
            long count = logs.count();
            assertThat(count).isEqualTo(5);
        } catch (IOException | InvalidArgumentException e) {
            throw new RuntimeException(e);
        }
    }
}
