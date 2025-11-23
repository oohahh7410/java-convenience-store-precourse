package store.domain.inventory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Inventory 도메인 테스트")
class InventoryTest {

    @Test
    @DisplayName("재고 목록으로 Inventory를 생성할 수 있다")
    void createSuccess() {
        Product product = new Product("콜라", new Money(1000));
        Stock stock = new Stock(new Quantity(10));

        Inventory inventory = new Inventory(Map.of(product, stock));

        assertThat(inventory.getStock(product)).isEqualTo(stock);
    }

    @Test
    @DisplayName("재고가 있는 상품의 수량을 정상적으로 차감한다")
    void deductSuccess() {
        Product product = new Product("콜라", new Money(1000));
        Stock stock = new Stock(new Quantity(10));
        Inventory inventory = new Inventory(Map.of(product, stock));

        inventory.deduct(product, new Quantity(3));

        assertThat(inventory.getStock(product).getQuantity())
                .isEqualTo(new Quantity(7));
    }

    @Test
    @DisplayName("존재하지 않는 상품 재고를 차감하려 하면 IllegalArgumentException이 발생한다")
    void deductFailNoProduct() {
        Product cola = new Product("콜라", new Money(1000));
        Product soda = new Product("사이다", new Money(1000));
        Inventory inventory = new Inventory(Map.of(cola, new Stock(new Quantity(10))));

        assertThatThrownBy(() -> inventory.deduct(soda, new Quantity(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("재고보다 많은 수량을 차감하려 하면 InsufficientStockException이 발생한다")
    void deductFailInsufficient() {
        Product product = new Product("콜라", new Money(1000));
        Stock stock = new Stock(new Quantity(2));
        Inventory inventory = new Inventory(Map.of(product, stock));

        assertThatThrownBy(() -> inventory.deduct(product, new Quantity(5)))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("상품 이름으로 Product 객체를 조회한다")
    void findProductByName() {
        Product cola = new Product("콜라", new Money(1000));
        Inventory inventory = new Inventory(Map.of(cola, new Stock(new Quantity(10))));

        Product found = inventory.getProduct("콜라");

        assertThat(found).isEqualTo(cola);
    }
}