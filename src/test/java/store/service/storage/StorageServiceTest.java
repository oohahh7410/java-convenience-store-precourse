package store.service.storage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;
import store.domain.storage.StoredItem;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("StorageService 보관 서비스 테스트")
class StorageServiceTest {

    @Nested
    @DisplayName("상품 보관 시")
    class StoreTest {

        @Test
        @DisplayName("새로운 상품을 보관하면 보관소에 추가된다")
        void storeNewProduct() {
            StorageService storageService = new StorageService();
            Product cola = new Product("콜라", new Money(1_000));

            storageService.store(cola, new Quantity(2));

            List<StoredItem> storedItems = storageService.getStoredItems();
            assertThat(storedItems).hasSize(1);
            assertThat(storedItems.get(0).getProduct()).isEqualTo(cola);
            assertThat(storedItems.get(0).getQuantity()).isEqualTo(new Quantity(2));
        }

        @Test
        @DisplayName("이미 보관된 상품을 다시 보관하면 수량이 합산된다")
        void storeExistingProduct() {
            StorageService storageService = new StorageService();
            Product cola = new Product("콜라", new Money(1_000));

            storageService.store(cola, new Quantity(1));
            storageService.store(cola, new Quantity(3));

            List<StoredItem> storedItems = storageService.getStoredItems();
            assertThat(storedItems).hasSize(1);
            assertThat(storedItems.get(0).getProduct()).isEqualTo(cola);
            assertThat(storedItems.get(0).getQuantity()).isEqualTo(new Quantity(4));
        }

        @Test
        @DisplayName("상품이 null이면 예외가 발생한다")
        void storeFailProductNull() {
            StorageService storageService = new StorageService();

            assertThatThrownBy(() -> storageService.store(null, new Quantity(1)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("수량이 null이면 예외가 발생한다")
        void storeFailQuantityNull() {
            StorageService storageService = new StorageService();
            Product cola = new Product("콜라", new Money(1_000));

            assertThatThrownBy(() -> storageService.store(cola, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    @Nested
    @DisplayName("보관된 아이템 조회 시")
    class GetStoredItemsTest {

        @Test
        @DisplayName("반환된 보관 아이템 목록은 수정할 수 없다")
        void getStoredItemsReturnsUnmodifiableList() {
            StorageService storageService = new StorageService();
            Product cola = new Product("콜라", new Money(1_000));
            storageService.store(cola, new Quantity(1));

            List<StoredItem> storedItems = storageService.getStoredItems();

            assertThatThrownBy(storedItems::clear)
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }
}
