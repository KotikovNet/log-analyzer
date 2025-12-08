package academy.CustomExceptions;

/** Переданы некорректные аргументы командной строки */
public class InvalidArgumentException extends Exception {
    public InvalidArgumentException(String message) {
        super(message);
    }
}
