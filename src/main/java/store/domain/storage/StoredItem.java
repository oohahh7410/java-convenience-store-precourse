package store.domain.storage;

import store.domain.common.Quantity;
import store.domain.product.Product;

public class StoredItem {

    private final Product product;
    private final Quantity quantity;

    public StoredItem(Product product, Quantity quantity) {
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

    public Product getProduct() {
        return product;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public StoredItem addQuantity(Quantity addend) {
        // addend null 체크는 Quantity.plus()에게 위임하거나, 필요 시점에 추가
        Quantity newQuantity = this.quantity.plus(addend);
        return new StoredItem(product, newQuantity);
    }
}