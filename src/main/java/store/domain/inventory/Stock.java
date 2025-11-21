package store.domain.inventory;

import store.domain.common.Quantity;
import java.util.Objects;

public class Stock {

    private final Quantity quantity;

    public Stock(Quantity quantity) {
        validate(quantity);
        this.quantity = quantity;
    }

    private void validate(Quantity quantity) {
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 재고 수량은 필수입니다.");
        }
    }

    public Stock deduct(Quantity amount) {
        try {
            Quantity next = this.quantity.minus(amount);
            return new Stock(next);
        } catch (IllegalArgumentException e) {
            throw new InsufficientStockException("재고가 부족합니다.");
        }
    }

    public Quantity getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Stock stock = (Stock) o;
        return Objects.equals(quantity, stock.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(quantity);
    }
}
