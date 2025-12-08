package academy.CustomExceptions;

/** Удаленный файл по указанному пути не найден */
public class RemoteFileNotFoundException extends Exception {
    public RemoteFileNotFoundException(String message) {
        super(message);
    }
}
