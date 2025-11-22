package store.domain.storage;

import store.domain.common.Quantity;
import store.domain.product.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoredItems {

    private final Map<Product, StoredItem> items;

    public StoredItems() {
        this.items = new LinkedHashMap<>();
    }

    public void addItem(Product product, Quantity quantity) {
        validate(product, quantity);

        if (items.containsKey(product)) {
            StoredItem existing = items.get(product);
            items.put(product, existing.addQuantity(quantity));
            return;
        }
        items.put(product, new StoredItem(product, quantity));
    }

    private void validate(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 필수입니다.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 수량은 필수입니다.");
        }
    }

    public List<StoredItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }
}