package store.domain.cart;

import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import java.util.Objects;

public class CartItem {

    private final Product product;
    private final Quantity quantity;

    public CartItem(Product product, Quantity quantity) {
        validate(product, quantity);
        this.product = product;
        this.quantity = quantity;
    }

    private void validate(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 필수입니다.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 수량은 필수입니다.");
        }
    }

    public CartItem addQuantity(Quantity quantity) {
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 추가할 수량은 필수입니다.");
        }
        return new CartItem(product, this.quantity.plus(quantity));
    }

    public Money calculateTotalPrice() {
        return product.getPrice().multiply(quantity.getCount());
    }

    public Product getProduct() {
        return product;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return Objects.equals(product, cartItem.product) &&
                Objects.equals(quantity, cartItem.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(product, quantity);
    }
}