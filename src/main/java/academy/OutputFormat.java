package academy;

import academy.CustomExceptions.UnsupportedFormatException;
import java.util.Arrays;

/** Enum для формата вывода результатов. */
public enum OutputFormat {
    JSON(".json"),
    MARKDOWN(".md");

    private final String extension;

    OutputFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    /**
     * Возвращает формат по строковому обозначению.
     *
     * @param s строка с форматом
     * @return {@link OutputFormat}
     * @throws UnsupportedFormatException если на вход передан неподдерживаемый формат
     */
    public static OutputFormat fromString(String s) throws UnsupportedFormatException {
        return Arrays.stream(values())
                .filter(f -> f.name().equalsIgnoreCase(s.trim()))
                .findFirst()
                .orElseThrow(() -> new UnsupportedFormatException("Unsupported format: " + s));
    }
}
