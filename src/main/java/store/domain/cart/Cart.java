package store.domain.cart;

import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {

    private final Map<Product, CartItem> items = new LinkedHashMap<>();

    public void addItem(Product product, Quantity quantity) {
        validate(product, quantity);
        if (items.containsKey(product)) {
            CartItem existingItem = items.get(product);
            items.put(product, existingItem.addQuantity(quantity));
            return;
        }
        items.put(product, new CartItem(product, quantity));
    }

    public Money calculateTotalPrice() {
        return items.values().stream()
                .map(CartItem::calculateTotalPrice)
                .reduce(new Money(0), Money::plus);
    }

    public List<CartItem> getItems() {
        return List.copyOf(items.values());
    }

    public Quantity getQuantityOf(Product product) {
        if (items.containsKey(product)) {
            return items.get(product).getQuantity();
        }
        return new Quantity(0);
    }

    private void validate(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 필수입니다.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 수량은 필수입니다.");
        }
    }
}