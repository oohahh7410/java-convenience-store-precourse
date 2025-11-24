package store.repository;

import store.domain.common.Quantity;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class DisposalRepository {

    private final Map<String, Quantity> disposedItems = new LinkedHashMap<>();

    public void save(String productName, Quantity quantity) {
        validate(productName, quantity);
        disposedItems.put(productName.trim(), quantity);
    }

    public Map<String, Quantity> findAll() {
        return Collections.unmodifiableMap(disposedItems);
    }

    private void validate(String productName, Quantity quantity) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 폐기 상품명은 비어 있을 수 없습니다.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 수량은 필수입니다.");
        }
    }
}
