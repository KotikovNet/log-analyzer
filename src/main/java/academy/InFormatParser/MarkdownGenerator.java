package academy.InFormatParser;

import academy.DTO.ResourceStat;
import academy.DTO.ResponseCodeStat;
import academy.DTO.StatsView;
import org.commonmark.node.Document;
import org.commonmark.node.Heading;
import org.commonmark.node.Paragraph;
import org.commonmark.node.Text;
import org.commonmark.renderer.text.TextContentRenderer;

/** Класс для генерации отчета в markdown формате. */
public class MarkdownGenerator {

    /**
     * Создает отчет со статистикой в markdown формате.
     *
     * @param stats статистика логов
     * @return строка с отчетом в markdown формате
     */
    public String toMarkdown(StatsView stats) {
        Document doc = new Document();

        doc.appendChild(heading("Общая информация"));
        doc.appendChild(paragraph(buildCommonInfo(stats)));

        doc.appendChild(heading("Запрашиваемые ресурсы"));
        doc.appendChild(paragraph(buildResources(stats)));

        doc.appendChild(heading("Коды ответа"));
        doc.appendChild(paragraph(buildResponseCodes(stats)));

        TextContentRenderer renderer = TextContentRenderer.builder().build();

        return renderer.render(doc);
    }

    /**
     * Создает заголовок.
     *
     * @param text текст в заголовке
     * @return заголовок
     */
    private Heading heading(String text) {
        Heading head = new Heading();
        head.setLevel(4);
        head.appendChild(new Text(text));

        return head;
    }

    /**
     * Создает абзац.
     *
     * @param text текст абзаца
     * @return абзац
     */
    private Paragraph paragraph(String text) {
        Paragraph paragraph = new Paragraph();
        paragraph.appendChild(new Text("\n" + text + "\n"));

        return paragraph;
    }

    /**
     * Формирует таблицу с общей информацией
     *
     * @param stats статистика логов
     * @return строка с таблицей
     */
    private String buildCommonInfo(StatsView stats) {
        String files = String.join(", ", stats.files());
        String total = String.format("%11d", stats.totalRequestsCount());
        String avg = String.format("%11s", stats.responseSizeInBytes().average() + "b");
        String p95 = String.format("%11s", stats.responseSizeInBytes().p95() + "b");

        String from;
        if (stats.fromDate() != null && !stats.fromDate().isBlank()) {
            from = stats.fromDate();
        } else from = "-";

        String to;
        if (stats.toDate() != null && !stats.toDate().isBlank()) {
            to = stats.toDate();
        } else to = "-";

        return String.format(
                "|        Метрика        |     Значение |%n" + "|:---------------------:|-------------:|%n"
                        + "|       Файл(-ы)        | `%s` |%n"
                        + "|    Начальная дата     | %12s |%n"
                        + "|     Конечная дата     | %12s |%n"
                        + "|  Количество запросов  | %12s |%n"
                        + "| Средний размер ответа | %12s |%n"
                        + "|  95p размера ответа   | %12s |%n",
                files, from, to, total, avg, p95);
    }

    /**
     * Формирует таблицу с запрашиваемыми ресурсами
     *
     * @param stats статистика логов
     * @return строка с таблицей
     */
    private String buildResources(StatsView stats) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("|     Ресурс      | Количество |%n"));
        sb.append(String.format("|:---------------:|-----------:|%n"));

        for (ResourceStat r : stats.resources()) {
            sb.append(String.format("| `%-13s` | %10d |%n", r.resource(), r.totalRequestsCount()));
        }

        return sb.toString();
    }

    /**
     * Формирует таблицу с кодами ответов
     *
     * @param stats статистика логов
     * @return строка с таблицей
     */
    private String buildResponseCodes(StatsView stats) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("| Код | Количество |%n"));
        sb.append(String.format("|:---:|-----------:|%n"));

        for (ResponseCodeStat c : stats.responseCodes()) {
            sb.append(String.format("| %3d | %10d |%n", c.code(), c.totalResponsesCount()));
        }

        return sb.toString();
    }
}
