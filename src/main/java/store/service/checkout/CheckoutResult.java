package store.service.checkout;

import store.domain.common.Money;
import store.domain.storage.StoredItem;

import java.util.Collections;
import java.util.List;

public class CheckoutResult {

    private final Money totalPrice;
    private final List<StoredItem> storedItems;

    public CheckoutResult(Money totalPrice) {
        this(totalPrice, Collections.emptyList());
    }

    public CheckoutResult(Money totalPrice, List<StoredItem> storedItems) {
        validate(totalPrice, storedItems);
        this.totalPrice = totalPrice;
        this.storedItems = List.copyOf(storedItems);
    }

    private void validate(Money totalPrice, List<StoredItem> storedItems) {
        if (totalPrice == null) {
            throw new IllegalArgumentException("[ERROR] 결제 금액은 필수입니다.");
        }
        if (storedItems == null) {
            throw new IllegalArgumentException("[ERROR] 보관 상품 목록은 필수입니다.");
        }
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public List<StoredItem> getStoredItems() {
        return storedItems;
    }
}
