package academy;

import academy.CustomExceptions.FileNotFoundException;
import academy.CustomExceptions.InvalidArgumentException;
import academy.CustomExceptions.InvalidDateException;
import academy.CustomExceptions.RemoteFileNotFoundException;
import academy.CustomExceptions.UnsupportedFileExtensionException;
import academy.CustomExceptions.UnsupportedFormatException;
import java.nio.file.FileAlreadyExistsException;
import picocli.CommandLine;

/** Маппер исключений в коды выхода для picocli. */
public class ExitCodeMapper implements CommandLine.IExitCodeExceptionMapper {

    /**
     * Возвращает код выхода программы исходя из типа исключения.
     *
     * @param t исключение
     * @return 2 при некорректном использовании программы, 1 при непредвиденных ошибках
     */
    @Override
    public int getExitCode(Throwable t) {
        Throwable cause = unwrap(t);

        if (cause instanceof CommandLine.ParameterException) {
            return 2;
        }

        if (cause instanceof InvalidArgumentException
                || cause instanceof InvalidDateException
                || cause instanceof FileNotFoundException
                || cause instanceof RemoteFileNotFoundException
                || cause instanceof UnsupportedFileExtensionException
                || cause instanceof UnsupportedFormatException
                || cause instanceof FileAlreadyExistsException) {
            return 2;
        }

        return 1;
    }

    /**
     * Разворачивает RuntimeException до исходной причины.
     *
     * @param t обертка из исключений
     * @return исходная причина исключения
     */
    private static Throwable unwrap(Throwable t) {

        while (t.getCause() != null && t instanceof RuntimeException) {
            t = t.getCause();
        }

        return t;
    }
}
