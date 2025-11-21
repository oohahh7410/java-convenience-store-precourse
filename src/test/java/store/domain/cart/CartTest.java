package store.domain.cart;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Cart 도메인 테스트")
class CartTest {

    @Nested
    @DisplayName("Cart 생성 시")
    class CreateTest {

        @Test
        @DisplayName("빈 Cart를 생성할 수 있다")
        void createEmptyCart() {
            Cart cart = new Cart();

            assertThat(cart.getItems()).isEmpty();
        }
    }

    @Nested
    @DisplayName("상품 추가 시")
    class AddItemTest {

        @Test
        @DisplayName("새로운 상품을 Cart에 추가한다")
        void addNewItem() {
            Cart cart = new Cart();
            Product cola = new Product("콜라", new Money(1000));

            cart.addItem(cola, new Quantity(2));

            assertThat(cart.getItems()).hasSize(1);
            assertThat(cart.getQuantityOf(cola)).isEqualTo(new Quantity(2));
        }

        @Test
        @DisplayName("이미 존재하는 상품을 추가하면 수량이 합산된다")
        void addExistingItem() {
            Cart cart = new Cart();
            Product cola = new Product("콜라", new Money(1000));

            cart.addItem(cola, new Quantity(1));
            cart.addItem(cola, new Quantity(3));

            assertThat(cart.getQuantityOf(cola)).isEqualTo(new Quantity(4));
        }

        @Test
        @DisplayName("상품이 null이면 예외가 발생한다")
        void addItemProductNullFail() {
            Cart cart = new Cart();

            assertThatThrownBy(() -> cart.addItem(null, new Quantity(1)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("수량이 null이면 예외가 발생한다")
        void addItemQuantityNullFail() {
            Cart cart = new Cart();
            Product cola = new Product("콜라", new Money(1000));

            assertThatThrownBy(() -> cart.addItem(cola, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    @Nested
    @DisplayName("총 가격 계산 시")
    class TotalPriceTest {

        @Test
        @DisplayName("Cart에 담긴 모든 상품 금액의 합을 계산한다")
        void calculateTotalPrice() {
            Cart cart = new Cart();

            Product cola = new Product("콜라", new Money(1000));
            Product snack = new Product("과자", new Money(1500));

            cart.addItem(cola, new Quantity(2));   // 2000
            cart.addItem(snack, new Quantity(3));  // 4500

            Money total = cart.calculateTotalPrice();

            assertThat(total).isEqualTo(new Money(6500));
        }

        @Test
        @DisplayName("빈 Cart의 총 가격은 0원이다")
        void calculateTotalPriceEmpty() {
            Cart cart = new Cart();

            Money total = cart.calculateTotalPrice();

            assertThat(total).isEqualTo(new Money(0));
        }
    }
}
