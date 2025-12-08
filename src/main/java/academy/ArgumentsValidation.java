package academy;

import academy.CustomExceptions.DirectoryNotAccessibleException;
import academy.CustomExceptions.FileNotFoundException;
import academy.CustomExceptions.InvalidArgumentException;
import academy.CustomExceptions.InvalidDateException;
import academy.CustomExceptions.RemoteFileNotFoundException;
import academy.CustomExceptions.UnsupportedFileExtensionException;
import academy.CustomExceptions.UnsupportedFormatException;
import academy.DTO.ArgumentsDTO;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Класс для валидации аргументов введенных пользователем через командную строку.
 *
 * <p>Проверка включает:
 *
 * <p>- наличие обязательных параметров;
 *
 * <p>- верность путей к одному или нескольким локальным файлам, а также к удаленному файлу;
 *
 * <p>- соответствие поддерживаемому формату;
 *
 * <p>- корректность выходного файла;
 *
 * <p>- ожидаемый формат даты и верный диапазон.
 */
public record ArgumentsValidation(ArgumentsDTO args) {

    private static final Logger LOGGER = LogManager.getLogger(ArgumentsValidation.class);

    /**
     * Выполняет полную проверку аргументов.
     *
     * @throws InvalidArgumentException если переданы некорректные аргументы командной строки
     * @throws IOException если ошибка при работе с файлами
     * @throws FileNotFoundException если файл по указанному пути не найден
     * @throws RemoteFileNotFoundException если при запросе удаленного файла внешняя система вернула ошибку
     * @throws UnsupportedFileExtensionException файл не соответствует поддерживаемому формату
     * @throws UnsupportedFormatException если на вход передан неподдерживаемый формат
     * @throws DirectoryNotAccessibleException если директория недоступна для записи
     * @throws InvalidDateException если даты не соответствуют формату ISO8601 или from >= to
     * @throws InterruptedException если выполнение HTTP-запроса прервано
     */
    public void validateAll()
            throws InvalidArgumentException, IOException, FileNotFoundException, RemoteFileNotFoundException,
                    UnsupportedFileExtensionException, UnsupportedFormatException, DirectoryNotAccessibleException,
                    InvalidDateException, InterruptedException {
        validatePath();
        validateFormat();
        validateOutput();
        validateDates();
    }

    /**
     * Определяет тип переданного файла (локальный, удаленный, несколько файлов) и выполняет соответствующую проверку.
     *
     * <p>Для удаленного файла это {@link #validateRemoteFile(String)}
     *
     * <p>Для локального файла это {@link #validateLocalFile(String)}
     *
     * <p>Для нескольких файлов это {@link #validateLocalGlobFile(String)}
     */
    private void validatePath()
            throws RemoteFileNotFoundException, IOException, InterruptedException, UnsupportedFileExtensionException,
                    FileNotFoundException, InvalidArgumentException {
        String path = args.path();

        if (path.startsWith("http://") || path.startsWith("https://")) {
            validateRemoteFile(path);
            return;
        }

        if (path.contains("*")) {
            validateLocalGlobFile(path);
            return;
        }

        validateLocalFile(path);
    }

    /**
     * Проверка, что файл соответствует поддерживаемому формату.
     *
     * @param filePath путь к файлу
     */
    private void validateFileExtension(String filePath) throws UnsupportedFileExtensionException {
        if (!(filePath.endsWith(".log") || filePath.endsWith(".txt"))) {
            LOGGER.error("The file doesn't match the supported format: {}", filePath);
            throw new UnsupportedFileExtensionException("The file doesn't match the supported format: " + filePath);
        }
    }

    /**
     * Проверка, что локальный файл существует и соответствует поддерживаемому формату.
     *
     * @param filePath путь к файлу
     */
    private void validateLocalFile(String filePath) throws FileNotFoundException, UnsupportedFileExtensionException {
        Path path = Path.of(filePath);

        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            LOGGER.error("Local file not found: {}", path);
            throw new FileNotFoundException(filePath);
        }

        validateFileExtension(filePath);
    }

    /**
     * Проверка корректности удаленного файла.
     *
     * @param url URL удалённого файла
     */
    private void validateRemoteFile(String url) throws IOException, InterruptedException, RemoteFileNotFoundException {
        URI uri = URI.create(url);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(uri)
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());

        int status = response.statusCode();

        if (status >= 400) {
            LOGGER.error("Remote file is unavailable. Status code {} for {}", status, uri);
            throw new RemoteFileNotFoundException("Remote file is unavailable. Status code " + status);
        }
    }

    /**
     * Проверка нескольких файлов с glob шаблоном.
     *
     * @param path glob-шаблон
     */
    private void validateLocalGlobFile(String path)
            throws IOException, FileNotFoundException, UnsupportedFileExtensionException, InvalidArgumentException {
        Path patternPath = Path.of(path);

        Path dir = patternPath.getParent();
        if (dir == null) dir = Path.of(".");

        Path fileName = patternPath.getFileName();
        if (fileName == null) {
            throw new InvalidArgumentException("Invalid file pattern: " + path);
        }

        String glob = fileName.toString();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, glob)) {
            boolean haveAnyFiles = false;

            for (Path p : stream) {
                haveAnyFiles = true;
                validateFileExtension(p.toString());
            }

            if (!haveAnyFiles) {
                LOGGER.error("No files matching the glob template: {}", path);
                throw new FileNotFoundException("No files matching the glob template " + path);
            }
        }
    }

    /** Проверка корректности переданного формата вывода результатов */
    private void validateFormat() throws UnsupportedFormatException {
        try {
            OutputFormat.fromString(args.format());
        } catch (UnsupportedFormatException e) {
            LOGGER.error("An unsupported format was sent to the input: {}", args.format());
            throw e;
        }
    }

    /**
     * Проверка выходного файла.
     *
     * @throws FileAlreadyExistsException если файл уже существует
     */
    private void validateOutput()
            throws FileAlreadyExistsException, DirectoryNotAccessibleException, UnsupportedFileExtensionException,
                    UnsupportedFormatException {
        Path out = Path.of(args.output());

        if (Files.exists(out)) {
            LOGGER.error("The file in the specified path already exists {}", out);
            throw new FileAlreadyExistsException("The file in the specified path already exists " + out);
        }

        Path dir = out.getParent();
        if (dir != null && (!Files.exists(dir) || !Files.isWritable(dir))) {
            LOGGER.error("The directory is not writable: {}", dir);
            throw new DirectoryNotAccessibleException("The directory is not writable: " + dir);
        }

        OutputFormat format = OutputFormat.fromString(args.format());
        String expectedExt = format.getExtension();

        if (!out.toString().toLowerCase().endsWith(expectedExt)) {
            LOGGER.error("The output file extension {} doesn't match the expected format {}", out, format);
            throw new UnsupportedFileExtensionException(
                    "The output file extension doesn't match the expected format: " + format);
        }
    }

    /** Проверка корректности формата и диапазона введенных дат. */
    private void validateDates() throws InvalidDateException {
        String fromStr = args.fromDate();
        String toStr = args.toDate();

        LocalDate from = null;
        LocalDate to = null;

        try {
            if (fromStr != null && !fromStr.isBlank()) {
                from = LocalDate.parse(fromStr, DateTimeFormatter.ISO_DATE);
            }

            if (toStr != null && !toStr.isBlank()) {
                to = LocalDate.parse(toStr, DateTimeFormatter.ISO_DATE);
            }
        } catch (DateTimeParseException e) {
            LOGGER.error("Dates {} {} do not match the ISO8601 format (YYYY-MM-DD)", fromStr, toStr);
            throw new InvalidDateException("Dates do not match the ISO8601 format (YYYY-MM-DD)");
        }

        if (from != null && to != null && !from.isBefore(to)) {
            LOGGER.error("Invalid date range. fromDate {} must be before toDate {}", fromStr, toStr);
            throw new InvalidDateException("Invalid date range. fromDate must be before toDate");
        }
    }
}
