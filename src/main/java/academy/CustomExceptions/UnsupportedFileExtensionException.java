package academy.CustomExceptions;

/** Расширение файла не соответствует ожидаемому */
public class UnsupportedFileExtensionException extends Exception {
    public UnsupportedFileExtensionException(String message) {
        super(message);
    }
}
