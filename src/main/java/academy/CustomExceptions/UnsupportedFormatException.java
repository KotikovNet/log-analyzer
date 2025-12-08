package academy.CustomExceptions;

/** На вход передан неподдерживаемый формат */
public class UnsupportedFormatException extends Exception {
    public UnsupportedFormatException(String message) {
        super(message);
    }
}
