package store.domain.inventory;

public class InsufficientStockException extends IllegalArgumentException {

    public InsufficientStockException(String message) {
        super("[ERROR] " + message);
    }
}