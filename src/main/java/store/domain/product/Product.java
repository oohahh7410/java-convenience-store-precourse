package store.domain.product;

import store.domain.common.Money;

import java.util.Objects;

public class Product {

    private static final String ERROR_INVALID_NAME = "[ERROR] 상품명은 비어 있을 수 없습니다.";
    private static final String ERROR_PRICE_NULL = "[ERROR] 상품 가격은 null일 수 없습니다.";

    private final String name;
    private final Money price;
    private final String promotionName;

    public Product(String name, Money price) {
        this(name, price, null);
    }

    public Product(String name, Money price, String promotionName) {
        validateName(name);
        validatePrice(price);
        this.name = name;
        this.price = price;
        this.promotionName = promotionName;
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(ERROR_INVALID_NAME);
        }
    }

    private void validatePrice(Money price) {
        if (price == null) {
            throw new IllegalArgumentException(ERROR_PRICE_NULL);
        }
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    public String getPromotionName() {
        return promotionName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(name, product.name) &&
                Objects.equals(price, product.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, price);
    }
}
