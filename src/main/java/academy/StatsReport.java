package academy;

import academy.DTO.ArgumentsDTO;
import academy.DTO.StatsView;
import academy.InFormatParser.InFormatParser;
import academy.InFormatParser.InJsonParser;
import academy.InFormatParser.InMarkdownParser;
import java.nio.file.Files;
import java.nio.file.Path;

/** Класс для вывода статистики в различных форматах. */
public class StatsReport {
    StatsView logStats;

    public StatsReport(StatsView logStats) {
        this.logStats = logStats;
    }

    /**
     * Выводит статистику в файл в указанном формате.
     *
     * @param args аргументы с параметрами
     * @throws Exception если ошибки парсинга или записи в файл
     */
    public void writeToFile(ArgumentsDTO args) throws Exception {
        OutputFormat format = OutputFormat.fromString(args.format());
        InFormatParser parser = createParser(format, logStats);

        String result = parser.parse();
        Path out = Path.of(args.output());
        Files.writeString(out, result);
    }

    /**
     * Создает парсер для заданного формата.
     *
     * @param format формат выходного файла
     * @param stats статистика логов
     * @return для json формата {@link InJsonParser}, для markdown формата {@link InMarkdownParser}
     */
    private InFormatParser createParser(OutputFormat format, StatsView stats) {
        return switch (format) {
            case JSON -> new InJsonParser(stats);
            case MARKDOWN -> new InMarkdownParser(stats);
        };
    }
}
