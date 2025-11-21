package store.domain.inventory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Quantity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Stock 도메인 테스트")
class StockTest {

    @Test
    @DisplayName("재고는 초기 수량을 가지고 생성된다")
    void createSuccess() {
        Quantity quantity = new Quantity(10);

        Stock stock = new Stock(quantity);

        assertThat(stock.getQuantity()).isEqualTo(new Quantity(10));
    }

    @Test
    @DisplayName("재고를 차감하면 줄어든 수량을 가진 새로운 Stock이 반환된다 (불변성)")
    void decreaseSuccess() {
        Stock stock = new Stock(new Quantity(10));
        Quantity demand = new Quantity(3);

        Stock nextStock = stock.deduct(demand);

        assertThat(nextStock.getQuantity()).isEqualTo(new Quantity(7));
        assertThat(stock.getQuantity()).isEqualTo(new Quantity(10));
    }

    @Test
    @DisplayName("재고보다 많은 수량을 차감하려 하면 InsufficientStockException이 발생한다")
    void decreaseFailOverQuantity() {
        Stock stock = new Stock(new Quantity(5));
        Quantity demand = new Quantity(6);

        assertThatThrownBy(() -> stock.deduct(demand))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("재고 수량은 동등성(equals/hashCode) 비교가 가능하다")
    void equalsAndHashCode() {
        Stock s1 = new Stock(new Quantity(10));
        Stock s2 = new Stock(new Quantity(10));

        assertThat(s1).isEqualTo(s2);
        assertThat(s1.hashCode()).isEqualTo(s2.hashCode());
    }
}