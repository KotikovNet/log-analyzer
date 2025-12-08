package academy.InFormatParser;

import academy.DTO.StatsView;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Класс-парсер статистики в json формат. */
public class InJsonParser implements InFormatParser {
    private final StatsView logStats;
    private final ObjectMapper MAPPER = new ObjectMapper();

    public InJsonParser(StatsView logStats) {
        this.logStats = logStats;
    }

    @Override
    public String parse() throws Exception {
        return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(logStats);
    }
}
