package store.domain.cart;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Quantity;
import store.domain.common.Money;
import store.domain.product.Product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("CartItem 도메인 테스트")
class CartItemTest {

    @Nested
    @DisplayName("CartItem 생성 시")
    class CreateTest {

        @Test
        @DisplayName("상품과 수량으로 CartItem을 생성할 수 있다")
        void createSuccess() {
            Product product = new Product("콜라", new Money(1000));
            Quantity quantity = new Quantity(2);

            CartItem item = new CartItem(product, quantity);

            assertThat(item.getProduct()).isEqualTo(product);
            assertThat(item.getQuantity()).isEqualTo(quantity);
        }

        @Test
        @DisplayName("상품이 null이면 예외가 발생한다")
        void createFailProductNull() {
            Quantity quantity = new Quantity(2);

            assertThatThrownBy(() -> new CartItem(null, quantity))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("수량이 null이면 예외가 발생한다")
        void createFailQuantityNull() {
            Product product = new Product("콜라", new Money(1000));

            assertThatThrownBy(() -> new CartItem(product, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    @Nested
    @DisplayName("수량 추가 시 (불변)")
    class AddQuantityTest {

        @Test
        @DisplayName("수량을 추가하면 합산된 새로운 CartItem을 반환한다")
        void addQuantitySuccess() {
            Product product = new Product("콜라", new Money(1000));
            CartItem item = new CartItem(product, new Quantity(2));

            CartItem nextItem = item.addQuantity(new Quantity(3));

            assertThat(nextItem.getQuantity()).isEqualTo(new Quantity(5));
            assertThat(item.getQuantity()).isEqualTo(new Quantity(2));
        }

        @Test
        @DisplayName("추가할 수량이 null이면 예외가 발생한다")
        void addQuantityFailNull() {
            Product product = new Product("콜라", new Money(1000));
            CartItem item = new CartItem(product, new Quantity(2));

            assertThatThrownBy(() -> item.addQuantity(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    @Nested
    @DisplayName("총 가격 계산 시")
    class CalculatePriceTest {

        @Test
        @DisplayName("상품 가격 × 수량으로 총 가격을 계산한다")
        void calculateTotalPrice() {
            Product product = new Product("콜라", new Money(1000));
            CartItem item = new CartItem(product, new Quantity(3));

            Money total = item.calculateTotalPrice();

            assertThat(total).isEqualTo(new Money(3000));
        }
    }
}