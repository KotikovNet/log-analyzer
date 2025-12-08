package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.ArgumentsValidation;
import academy.CustomExceptions.FileNotFoundException;
import academy.CustomExceptions.InvalidDateException;
import academy.CustomExceptions.RemoteFileNotFoundException;
import academy.CustomExceptions.UnsupportedFileExtensionException;
import academy.CustomExceptions.UnsupportedFormatException;
import academy.DTO.ArgumentsDTO;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class ArgumentValidationTest {

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {

        String notExistFile = "example_not_exist.txt";

        ArgumentsDTO dto = new ArgumentsDTO(notExistFile, "json", "out.json", null, null);
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(FileNotFoundException.class, validation::validateAll);
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {

        ArgumentsDTO dto =
                new ArgumentsDTO("https://example.com/example_not_found.log", "json", "out.json", null, null);
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(RemoteFileNotFoundException.class, validation::validateAll);
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) throws IOException {
        Path tempFile = Files.createTempFile("test", extension);
        tempFile.toFile().deleteOnExit();

        ArgumentsDTO dto = new ArgumentsDTO(tempFile.toString(), "json", "out.json", null, null);
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(UnsupportedFileExtensionException.class, validation::validateAll);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String from) throws IOException {
        Path tempFile = Files.createTempFile("test", ".log");
        tempFile.toFile().deleteOnExit();

        ArgumentsDTO dto = new ArgumentsDTO(tempFile.toString(), "json", "out.json", from, "2024-01-01");
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(InvalidDateException.class, validation::validateAll);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("Пустая дата не должна вызывать ошибку")
    void test4_1(String from) throws IOException {
        Path tempFile = Files.createTempFile("test", ".log");
        tempFile.toFile().deleteOnExit();

        ArgumentsDTO dto = new ArgumentsDTO(tempFile.toString(), "json", "out.json", from, "2024-01-01");
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertDoesNotThrow(validation::validateAll);
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) throws IOException {
        Path tempFile = Files.createTempFile("test", ".log");
        tempFile.toFile().deleteOnExit();

        ArgumentsDTO dto = new ArgumentsDTO(tempFile.toString(), format, "out.json", null, null);
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(UnsupportedFormatException.class, validation::validateAll);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void test6(String format, String output) throws IOException {
        Path tempFile = Files.createTempFile("test", ".log");
        tempFile.toFile().deleteOnExit();

        ArgumentsDTO dto = new ArgumentsDTO(tempFile.toString(), format, output, null, null);
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(UnsupportedFileExtensionException.class, validation::validateAll);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws IOException {
        Path tempFile = Files.createTempFile("test", ".log");
        tempFile.toFile().deleteOnExit();

        Path output = Files.createTempFile("output", ".json");
        output.toFile().deleteOnExit();

        ArgumentsDTO dto = new ArgumentsDTO(tempFile.toString(), "json", output.toString(), null, null);
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(FileAlreadyExistsException.class, validation::validateAll);
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() throws IOException {
        Path tempFile = Files.createTempFile("log", ".log");
        tempFile.toFile().deleteOnExit();

        ArgumentsDTO dto = new ArgumentsDTO(tempFile.toString(), "json", "out.json", "2025-01-10", "2025-01-01");
        ArgumentsValidation validation = new ArgumentsValidation(dto);

        assertThrows(InvalidDateException.class, validation::validateAll);
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(Arguments.of("markdown", "./results.txt"), Arguments.of("json", "./results.md"));
    }
}
