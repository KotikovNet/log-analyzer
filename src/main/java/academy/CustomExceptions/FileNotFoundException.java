package academy.CustomExceptions;

/** Файл по конкретному пути не найден */
public class FileNotFoundException extends Exception {
    public FileNotFoundException(String message) {
        super(message);
    }
}
