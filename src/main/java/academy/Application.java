package academy;

import academy.CustomExceptions.FileNotFoundException;
import academy.CustomExceptions.InvalidArgumentException;
import academy.CustomExceptions.InvalidDateException;
import academy.CustomExceptions.RemoteFileNotFoundException;
import academy.CustomExceptions.UnsupportedFileExtensionException;
import academy.CustomExceptions.UnsupportedFormatException;
import academy.DTO.ArgumentsDTO;
import academy.DTO.JsonLogStats;
import academy.DTO.LogStats;
import academy.DTO.MdLogStats;
import academy.DTO.NginxLog;
import academy.DTO.StatsView;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    @Option(
            names = {"-p", "--path"},
            description = {"Path to one or more NGINX log files"},
            required = true)
    private String path;

    @Option(
            names = {"-f", "--format"},
            description = {"Output format of the results"},
            required = true)
    private String format;

    @Option(
            names = {"-o", "--output"},
            description = {"Path to the file where the program's result will be saved"},
            required = true)
    private String output;

    @Option(
            names = {"--from"},
            description = {"The starting date for specifying the time range"})
    private String fromDate;

    @Option(
            names = {"--to"},
            description = {"The end date for specifying the time range"})
    private String toDate;

    private static final String UNDEFINED_PARAMETER = "undefined";

    public static void main(String[] args) {
        debugArgs(Arrays.asList(args));

        CommandLine cmd = new CommandLine(new Application());
        cmd.setExitCodeExceptionMapper(new ExitCodeMapper());

        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        ArgumentsDTO args = new ArgumentsDTO(path, format, output, fromDate, toDate);

        LogStats logStats;
        try {
            logStats = getLogStats(args);
        } catch (InvalidArgumentException
                | IOException
                | FileNotFoundException
                | RemoteFileNotFoundException
                | UnsupportedFileExtensionException
                | UnsupportedFormatException
                | InvalidDateException
                | InterruptedException e) {
            throw new RuntimeException(e);
        }

        List<String> files;
        try {
            files = expandGlob(args.path());
        } catch (IOException | InvalidArgumentException e) {
            throw new RuntimeException(e);
        }

        StatsView stats;
        try {
            OutputFormat format = OutputFormat.fromString(args.format());
            stats = switch (format) {
                case JSON -> JsonLogStats.of(files, logStats);
                case MARKDOWN -> MdLogStats.of(files, logStats, args);
            };
        } catch (UnsupportedFormatException e) {
            throw new RuntimeException(e);
        }

        StatsReport statsReportService = new StatsReport(stats);
        try {
            statsReportService.writeToFile(args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static LogStats getLogStats(ArgumentsDTO args)
            throws InvalidArgumentException, IOException, FileNotFoundException, RemoteFileNotFoundException,
                    UnsupportedFileExtensionException, UnsupportedFormatException, InvalidDateException,
                    InterruptedException {

        new ArgumentsValidation(args).validateAll();

        LogFileParsing logFileParsing = new LogFileParsing();
        StatsCalculation statsCalculation = new StatsCalculation();

        try (Stream<NginxLog> logs = logFileParsing.parse(args)) {
            return statsCalculation.calculation(logs);
        }
    }

    private List<String> expandGlob(String path) throws IOException, InvalidArgumentException {

        if (path.startsWith("http://") || path.startsWith("https://")) {
            return List.of(path);
        }

        if (path.contains("*")) {
            Path patternPath = Path.of(path);

            Path dir = patternPath.getParent();
            if (dir == null) {
                dir = Path.of(".");
            }

            Path fileName = patternPath.getFileName();
            if (fileName == null) {
                throw new InvalidArgumentException("Invalid file pattern: " + path);
            }

            String glob = fileName.toString();

            List<String> result = new ArrayList<>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, glob)) {
                for (Path p : stream) {
                    if (Files.isRegularFile(p)) {
                        result.add(p.toString());
                    }
                }
            }

            return result;
        }

        return List.of(path);
    }

    // Note: нужно только для отладки, удалить в случае ненадобности
    @Deprecated(forRemoval = true)
    private static void debugArgs(List<String> args) {
        var argsPerParam = getArgumentsPerParameter(args);
        System.out.printf("Входные параметры программы: %s%n", argsPerParam);

        logPaths("Пути к лог-файлам", argsPerParam, "p", "path");
        logPaths("Пути к отчетам", argsPerParam, "o", "output");
    }

    private static Map<String, List<String>> getArgumentsPerParameter(List<String> args) {
        var argsPerParameter = new HashMap<String, List<String>>();
        argsPerParameter.put(UNDEFINED_PARAMETER, new ArrayList<>());

        var queue = new ArrayDeque<>(args);
        String currentParameter = null;
        while (!queue.isEmpty()) {
            var element = queue.removeFirst();
            if (element.startsWith("-")) {
                currentParameter = element.startsWith("--") ? element.substring(2) : element.substring(1);
                argsPerParameter.putIfAbsent(currentParameter, new ArrayList<>());
            } else {
                argsPerParameter
                        .get(Optional.ofNullable(currentParameter).orElse(UNDEFINED_PARAMETER))
                        .add(element);
            }
        }

        return argsPerParameter;
    }

    private static void logPaths(String description, Map<String, List<String>> argsPerParam, String... params) {
        var paths = new ArrayList<String>();
        for (var param : params) {
            paths.addAll(argsPerParam.getOrDefault(param, List.of()));
        }
        System.out.printf(
                "%s: %s%n",
                description,
                paths.stream()
                        .map(it -> it.contains("*")
                                ? "glob: " + it
                                : "path: %s, exists: %s".formatted(it, Files.exists(Path.of(it))))
                        .collect(Collectors.joining(";")));
    }
}
