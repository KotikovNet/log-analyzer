package academy;

import academy.CustomExceptions.InvalidArgumentException;
import academy.DTO.ArgumentsDTO;
import academy.DTO.NginxLog;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Парсер файлов с nginx логами в поток объектов {@link NginxLog} */
public class LogFileParsing {
    private static final Logger LOGGER = LogManager.getLogger(LogFileParsing.class);

    private static final Pattern LOG_PATTERN =
            Pattern.compile("^(\\S+) \\S+ \\S+ \\[(.+?)] \"(\\S+) (\\S+) (\\S+)\" (\\d{3}) (\\d+) \"-\" \"([^\"]*)\"$");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    /**
     * Парсит логи из локальных файлов, glob-шаблона или удалённого файла с фильтрацией по датам.
     *
     * @param data данные для парсинга
     * @return поток объектов {@link NginxLog}
     * @throws IOException если ошибка при чтении файлов
     * @throws InvalidArgumentException если переданы некорректные аргументы
     */
    public Stream<NginxLog> parse(ArgumentsDTO data) throws IOException, InvalidArgumentException {
        String input = data.path();
        String from = data.fromDate();
        String to = data.toDate();
        LOGGER.info("Start parse logs from input: {}", input);
        List<Path> files;

        Stream<NginxLog> logStream;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            logStream = parseRemoteFile(input);
        } else if (input.contains("*")) {
            files = expandGlob(input);
            logStream = parseLocalFiles(files);
        } else {
            files = List.of(Path.of(input));
            logStream = parseLocalFiles(files);
        }

        return logStream.filter(log -> dateFilter(log, from, to));
    }

    /**
     * Разворачивает glob-шаблон в список путей к файлам.
     *
     * @param path glob-шаблон пути
     * @return список путей к файлам
     * @throws IOException если ошибка при чтении файлов
     * @throws InvalidArgumentException если переданы некорректные аргументы
     */
    private List<Path> expandGlob(String path) throws IOException, InvalidArgumentException {
        LOGGER.info("Received glob pattern: {}", path);

        Path patternPath = Path.of(path);
        Path dir = patternPath.getParent();
        if (dir == null) dir = Path.of(".");

        Path fileName = patternPath.getFileName();
        if (fileName == null) {
            throw new InvalidArgumentException("Invalid file pattern: " + path);
        }

        String glob = fileName.toString();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, glob)) {
            List<Path> files = new ArrayList<>();

            for (Path p : stream) {
                if (Files.isRegularFile(p)) {
                    files.add(p);
                }
            }

            LOGGER.info("Glob {} deploy to {} files", path, files.size());

            return files;
        }
    }

    /**
     * Парсит локальные файлы с nginx логами в один поток объектов {@link NginxLog}.
     *
     * @param files список путей к лог-файлам
     * @return поток объектов {@link NginxLog}
     */
    private Stream<NginxLog> parseLocalFiles(List<Path> files) {

        return files.stream()
                .peek(p -> LOGGER.info("Start parse local log file: {}", p))
                .flatMap(path -> {
                    try {
                        return Files.lines(path)
                                .map(this::parseLine)
                                .flatMap(Optional::stream)
                                .onClose(() -> LOGGER.info("Finish parse local log file: {}", path));
                    } catch (IOException e) {
                        LOGGER.warn("Failed to read local file: {}", path, e);
                        return Stream.empty();
                    }
                });
    }

    /**
     * Парсит удаленный файл в поток объектов {@link NginxLog}.
     *
     * @param inputPath URL ссылка на файл
     * @return поток объектов {@link NginxLog}
     * @throws IOException если ошибка при чтении файла
     */
    @SuppressFBWarnings(value = "OS_OPEN_STREAM", justification = "Stream is closed via onClose() on returned Stream")
    private Stream<NginxLog> parseRemoteFile(String inputPath) throws IOException {
        LOGGER.info("Start parse remote log file: {}", inputPath);
        URI uri = URI.create(inputPath);
        InputStream in = uri.toURL().openStream();

        BufferedReader reader = new BufferedReader(new InputStreamReader(in));

        Stream<String> lines = reader.lines();

        return lines.map(this::parseLine).flatMap(Optional::stream).onClose(() -> {
            LOGGER.info("Finish parse remote log file: {}", inputPath);
            try {
                reader.close();
            } catch (IOException e) {
                LOGGER.warn("Fail close remote reader for {}", uri, e);
            }
        });
    }

    /**
     * Парсит одну строку nginx лога в объект {@link NginxLog}.
     *
     * @param line строка с логом
     * @return Optional с распарсенным {@link NginxLog} или пустой Optional
     */
    private Optional<NginxLog> parseLine(String line) {
        Matcher m = LOG_PATTERN.matcher(line.strip());

        if (!m.matches()) {
            LOGGER.warn("Line does not match pattern: {}", line);

            return Optional.empty();
        }

        try {
            String ip = m.group(1);
            OffsetDateTime date = OffsetDateTime.parse(m.group(2), DATE_FORMAT);
            String method = m.group(3);
            String path = m.group(4);
            String protocol = m.group(5);
            int status = Integer.parseInt(m.group(6));
            int size = Integer.parseInt(m.group(7));
            String userAgent = m.group(8);

            return Optional.of(new NginxLog(ip, date, method, path, protocol, status, size, userAgent));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse line: {}, error is {}", line, e.getMessage());

            return Optional.empty();
        }
    }

    /**
     * Predicate для фильтрации логов по датам.
     *
     * @param log лог в виде {@link NginxLog}
     * @param from начальная дата
     * @param to конечная дата
     * @return true если лог находится в диапазоне
     */
    private boolean dateFilter(NginxLog log, String from, String to) {

        LocalDate fromDate = null;
        LocalDate toDate = null;
        LocalDate date = log.dateTime().toLocalDate();

        if (from != null && !from.isBlank()) {
            fromDate = LocalDate.parse(from, DateTimeFormatter.ISO_DATE);
        }

        if (to != null && !to.isBlank()) {
            toDate = LocalDate.parse(to, DateTimeFormatter.ISO_DATE);
        }

        if (fromDate != null && toDate != null) {
            return !date.isBefore(fromDate) && !date.isAfter(toDate);
        }

        if (fromDate != null) {
            return !date.isBefore(fromDate);
        }

        if (toDate != null) {
            return !date.isAfter(toDate);
        }

        return true;
    }
}
