package store.domain.promotion;

import store.domain.product.Product;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class PromotionCatalog {

    private final Map<Product, Promotion> promotions;

    public PromotionCatalog(Map<Product, Promotion> promotions) {
        validate(promotions);
        this.promotions = new HashMap<>(promotions);
    }

    private void validate(Map<Product, Promotion> promotions) {
        if (promotions == null) {
            throw new IllegalArgumentException("[ERROR] 프로모션 목록은 필수입니다.");
        }
        if (promotions.keySet().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("[ERROR] 상품이 null인 프로모션은 등록할 수 없습니다.");
        }
        if (promotions.values().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("[ERROR] 프로모션이 null일 수 없습니다.");
        }
    }

    public void addPromotion(Product product, Promotion promotion) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 null일 수 없습니다.");
        }
        if (promotion == null) {
            throw new IllegalArgumentException("[ERROR] 프로모션은 null일 수 없습니다.");
        }
        promotions.put(product, promotion);
    }

    public Optional<Promotion> findPromotion(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 null일 수 없습니다.");
        }
        return Optional.ofNullable(promotions.get(product));
    }

    public Map<Product, Promotion> getAll() {
        return Collections.unmodifiableMap(promotions);
    }
}
