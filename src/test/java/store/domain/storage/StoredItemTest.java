package store.domain.storage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("StoredItem 도메인 테스트")
class StoredItemTest {

    @Nested
    @DisplayName("StoredItem 생성 시")
    class CreateTest {

        @Test
        @DisplayName("상품과 수량으로 보관 아이템을 생성할 수 있다")
        void createSuccess() {
            Product product = new Product("콜라", new Money(1_000));
            Quantity quantity = new Quantity(1);

            StoredItem storedItem = new StoredItem(product, quantity);

            assertThat(storedItem.getProduct()).isEqualTo(product);
            assertThat(storedItem.getQuantity()).isEqualTo(quantity);
        }

        @Test
        @DisplayName("상품이 null이면 예외가 발생한다")
        void createFailProductNull() {
            Quantity quantity = new Quantity(1);

            assertThatThrownBy(() -> new StoredItem(null, quantity))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("수량이 null이면 예외가 발생한다")
        void createFailQuantityNull() {
            Product product = new Product("콜라", new Money(1_000));

            assertThatThrownBy(() -> new StoredItem(product, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    @Nested
    @DisplayName("수량 추가 시 (불변)")
    class AddQuantityTest {

        @Test
        @DisplayName("수량을 추가하면 합산된 새로운 StoredItem을 반환한다")
        void addQuantitySuccess() {
            Product product = new Product("콜라", new Money(1_000));
            StoredItem storedItem = new StoredItem(product, new Quantity(2));

            StoredItem nextItem = storedItem.addQuantity(new Quantity(3));

            assertThat(nextItem.getProduct()).isEqualTo(product);
            assertThat(nextItem.getQuantity()).isEqualTo(new Quantity(5));
            assertThat(storedItem.getQuantity()).isEqualTo(new Quantity(2));
        }
    }
}
