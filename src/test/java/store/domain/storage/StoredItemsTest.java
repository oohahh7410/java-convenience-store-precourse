package store.domain.storage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("StoredItems 일급 컬렉션 테스트")
class StoredItemsTest {

    @Nested
    @DisplayName("아이템 추가 시")
    class AddTest {

        @Test
        @DisplayName("새로운 상품을 보관하면 목록에 추가된다")
        void addNewItem() {
            StoredItems storedItems = new StoredItems();
            Product cola = new Product("콜라", new Money(1_000));

            storedItems.addItem(cola, new Quantity(1));

            List<StoredItem> items = storedItems.getItems();
            assertThat(items).hasSize(1);
            assertThat(items.get(0).getProduct()).isEqualTo(cola);
        }

        @Test
        @DisplayName("이미 보관된 상품을 추가하면 수량이 합산된다")
        void addExistingItem() {
            StoredItems storedItems = new StoredItems();
            Product cola = new Product("콜라", new Money(1_000));

            storedItems.addItem(cola, new Quantity(1));
            storedItems.addItem(cola, new Quantity(2));

            List<StoredItem> items = storedItems.getItems();
            assertThat(items).hasSize(1);
            assertThat(items.get(0).getQuantity()).isEqualTo(new Quantity(3));
        }

        @Test
        @DisplayName("상품이 null이면 예외가 발생한다")
        void addFailProductNull() {
            StoredItems storedItems = new StoredItems();

            assertThatThrownBy(() -> storedItems.addItem(null, new Quantity(1)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("수량이 null이면 예외가 발생한다")
        void addFailQuantityNull() {
            StoredItems storedItems = new StoredItems();
            Product cola = new Product("콜라", new Money(1_000));

            assertThatThrownBy(() -> storedItems.addItem(cola, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    @Nested
    @DisplayName("보관 아이템 조회 시")
    class GetItemsTest {

        @Test
        @DisplayName("반환된 리스트는 수정할 수 없다")
        void getItemsReturnsUnmodifiableList() {
            Product cola = new Product("콜라", new Money(1_000));
            StoredItems storedItems = new StoredItems();
            storedItems.addItem(cola, new Quantity(1));

            List<StoredItem> items = storedItems.getItems();

            assertThatThrownBy(() -> items.clear())
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }
}