package academy.DTO;

import org.jetbrains.annotations.Nullable;

/**
 * Класс, который хранит все входные данные, переданные пользователем через командную строку.
 *
 * @param path путь к одному или нескольким NGINX лог-файлам
 * @param format формат вывода результатов
 * @param output путь до файла куда будет сохранен результат программы
 * @param fromDate начальная дата для указания временного диапазона
 * @param toDate конечная дата для указания временного диапазона
 */
public record ArgumentsDTO(
        String path, String format, String output, @Nullable String fromDate, @Nullable String toDate) {}
