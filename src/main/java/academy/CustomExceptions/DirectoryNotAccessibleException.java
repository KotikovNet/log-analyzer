package academy.CustomExceptions;

/** Директория недоступна для записи */
public class DirectoryNotAccessibleException extends RuntimeException {
    public DirectoryNotAccessibleException(String message) {
        super(message);
    }
}
