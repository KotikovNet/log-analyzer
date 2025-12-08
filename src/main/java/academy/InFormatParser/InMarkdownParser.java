package academy.InFormatParser;

import academy.DTO.StatsView;

/** Класс-парсер статистики в markdown формат. */
public class InMarkdownParser implements InFormatParser {
    private final StatsView logStats;
    private final MarkdownGenerator mdGenerator = new MarkdownGenerator();

    public InMarkdownParser(StatsView logStats) {
        this.logStats = logStats;
    }

    @Override
    public String parse() throws Exception {
        return mdGenerator.toMarkdown(logStats);
    }
}
