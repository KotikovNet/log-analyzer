package academy.CustomExceptions;

/** Некорректный формат даты */
public class InvalidDateException extends Exception {
    public InvalidDateException(String message) {
        super(message);
    }
}
