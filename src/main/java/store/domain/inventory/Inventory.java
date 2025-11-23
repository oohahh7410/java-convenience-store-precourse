package store.domain.inventory;

import store.domain.common.Quantity;
import store.domain.product.Product;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Inventory {

    private final Map<Product, Stock> stocks;

    public Inventory(Map<Product, Stock> stocks) {
        validate(stocks);
        this.stocks = new HashMap<>(stocks);
    }

    private void validate(Map<Product, Stock> stocks) {
        if (stocks == null) {
            throw new IllegalArgumentException("[ERROR] 재고 목록은 필수입니다.");
        }
    }

    public void deduct(Product product, Quantity quantity) {
        validateParam(product, quantity);
        Stock currentStock = getStock(product);
        Stock nextStock = currentStock.deduct(quantity);
        stocks.put(product, nextStock);
    }

    public Stock getStock(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 null일 수 없습니다.");
        }
        if (!stocks.containsKey(product)) {
            throw new IllegalArgumentException("[ERROR] 존재하지 않는 상품입니다.");
        }
        return stocks.get(product);
    }

    public Map<Product, Stock> getAllStocks() {
        return Collections.unmodifiableMap(stocks);
    }

    public Product getProduct(String name) {
        return stocks.keySet().stream()
                .filter(p -> p.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("[ERROR] 존재하지 않는 상품"));
    }

    private void validateParam(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 상품은 null일 수 없습니다.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 차감 수량은 null일 수 없습니다.");
        }
    }
}
