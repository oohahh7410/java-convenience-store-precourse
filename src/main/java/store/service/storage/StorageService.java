package store.service.storage;

import store.domain.common.Quantity;
import store.domain.product.Product;
import store.domain.storage.StoredItem;
import store.domain.storage.StoredItems;

import java.util.List;

public class StorageService {

    private final StoredItems storedItems;

    public StorageService() {
        this.storedItems = new StoredItems();
    }

    public void store(Product product, Quantity quantity) {
        validate(product, quantity);
        storedItems.addItem(product, quantity);
    }

    private void validate(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 필수입니다.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 수량은 필수입니다.");
        }
    }

    public List<StoredItem> getStoredItems() {
        return storedItems.getItems();
    }
}
