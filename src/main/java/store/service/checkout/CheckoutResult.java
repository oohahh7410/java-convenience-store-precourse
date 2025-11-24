package store.service.checkout;

import store.domain.common.Money;
import store.domain.product.Product;
import store.domain.storage.StoredItem;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CheckoutResult {

    private final Money totalPrice;
    private final List<StoredItem> storedItems;
    private final Map<Product, Integer> freeItemCounts;

    public CheckoutResult(Money totalPrice) {
        this(totalPrice, Collections.emptyList(), Collections.emptyMap());
    }

    public CheckoutResult(Money totalPrice, List<StoredItem> storedItems) {
        this(totalPrice, storedItems, Collections.emptyMap());
    }

    public CheckoutResult(
            Money totalPrice,
            List<StoredItem> storedItems,
            Map<Product, Integer> freeItemCounts
    ) {
        validate(totalPrice, storedItems, freeItemCounts);
        this.totalPrice = totalPrice;
        this.storedItems = List.copyOf(storedItems);
        this.freeItemCounts = Map.copyOf(freeItemCounts);
    }

    private void validate(Money totalPrice, List<StoredItem> storedItems, Map<Product, Integer> freeItemCounts) {
        if (totalPrice == null) {
            throw new IllegalArgumentException("[ERROR] 결제 금액은 필수입니다.");
        }
        if (storedItems == null) {
            throw new IllegalArgumentException("[ERROR] 보관 상품 목록은 필수입니다.");
        }
        if (freeItemCounts == null) {
            throw new IllegalArgumentException("[ERROR] 증정 상품 정보는 필수입니다.");
        }
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public List<StoredItem> getStoredItems() {
        return storedItems;
    }

    public Map<Product, Integer> getFreeItemCounts() {
        return freeItemCounts;
    }
}
