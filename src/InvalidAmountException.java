/**
 * InvalidAmountException - custom exception thrown when a money amount
 * is not valid (zero, negative, or unrealistically large).
 */
public class InvalidAmountException extends Exception {

    public InvalidAmountException(String message) {
        super(message);
    }
}
