package academy;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ApplicationTest {

    @Test
    @DisplayName("Базовая проверка работоспособности программы")
    void happyPathTest() throws IOException {
        String out = "test.json";
        String[] args = {"--path=src/test/resources/validLogsTest.txt", "--format=json", "--output", out};

        CommandLine cmd = new CommandLine(new Application());
        cmd.setExitCodeExceptionMapper(new ExitCodeMapper());
        int exitCode = cmd.execute(args);

        assertThat(exitCode).isEqualTo(0);

        File outputFile = new File(out);
        assertThat(outputFile).exists();
        assertThat(outputFile.length()).isGreaterThan(0);
        Files.delete(Path.of(out));
    }

    // перенес тест из ArgumentValidationTest, так как обработка идет самой picocli,
    // и тут больше проверка на код выхода программы
    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String argument) {
        String[] args =
                switch (argument) {
                    case "--path", "-p" -> new String[] {"--format=test", "--output=test"};
                    case "--output", "-o" -> new String[] {"--path=test", "--format=test"};
                    case "--format", "-f" -> new String[] {"--path=test", "--output=test"};
                    default -> throw new IllegalStateException("Unexpected value: " + argument);
                };

        CommandLine cmd = new CommandLine(new Application());
        cmd.setExitCodeExceptionMapper(new ExitCodeMapper());

        int exitCode = cmd.execute(args);

        assertThat(exitCode).isEqualTo(2);
    }

    // аналогично с предыдущим тестом
    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) {
        String[] args = {"--path=test", "--format=test", "--output=test", argument};
        CommandLine cmd = new CommandLine(new Application());
        cmd.setExitCodeExceptionMapper(new ExitCodeMapper());

        int exitCode = cmd.execute(args);

        assertThat(exitCode).isEqualTo(2);
    }
}
