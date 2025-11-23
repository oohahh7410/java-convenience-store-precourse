package store.service.checkout;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.cart.Cart;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.inventory.Stock;
import store.domain.product.Product;
import store.domain.promotion.Promotion;
import store.domain.promotion.PromotionCatalog;
import store.domain.promotion.PromotionGroupId;
import store.domain.storage.StoredItem;
import store.service.storage.StorageService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CheckoutService 결제 서비스 테스트")
class CheckoutServiceTest {

    private static final LocalDate START_DATE = LocalDate.of(2024, 1, 1);
    private static final LocalDate END_DATE = LocalDate.of(2024, 12, 31);
    private static final LocalDate IN_EVENT_DATE = LocalDate.of(2024, 6, 1);
    private static final LocalDate OUT_OF_EVENT_DATE = LocalDate.of(2023, 12, 31);

    @Nested
    @DisplayName("단일 상품 결제 시")
    class SingleProductCheckoutTest {

        @Test
        @DisplayName("2+1 행사 상품 3개 구매 시 1개 무료 처리되어 2개 가격만 결제된다")
        void checkoutWithTwoPlusOnePromotion() {
            Product cola = new Product("콜라", new Money(1_000));
            Inventory inventory = new Inventory(
                    Map.of(cola, new Stock(new Quantity(10)))
            );
            Promotion twoPlusOne = new Promotion(
                    "콜라 2+1", new Quantity(2), new Quantity(1), START_DATE, END_DATE,
                    new PromotionGroupId("DRINK_2+1_EVENT")
            );
            PromotionCatalog promotionCatalog = new PromotionCatalog(
                    Map.of(cola, twoPlusOne)
            );
            StorageService storageService = new StorageService();

            Cart cart = new Cart();
            cart.addItem(cola, new Quantity(3));

            CheckoutService checkoutService = new CheckoutService(inventory, promotionCatalog, storageService);

            CheckoutResult result = checkoutService.checkout(cart, IN_EVENT_DATE);

            assertThat(result.getTotalPrice()).isEqualTo(new Money(2_000));
        }

        @Test
        @DisplayName("프로모션이 없으면 정가 그대로 결제된다")
        void checkoutWithoutPromotion() {
            Product cola = new Product("콜라", new Money(1_000));
            Inventory inventory = new Inventory(
                    Map.of(cola, new Stock(new Quantity(10)))
            );
            PromotionCatalog promotionCatalog = new PromotionCatalog(Map.of());
            StorageService storageService = new StorageService();

            Cart cart = new Cart();
            cart.addItem(cola, new Quantity(3));

            CheckoutService checkoutService = new CheckoutService(inventory, promotionCatalog, storageService);

            CheckoutResult result = checkoutService.checkout(cart, IN_EVENT_DATE);

            assertThat(result.getTotalPrice()).isEqualTo(new Money(3_000));
        }

        @Test
        @DisplayName("프로모션 기간이 아니면 할인이 적용되지 않는다")
        void checkoutOutsidePromotionPeriod() {
            Product cola = new Product("콜라", new Money(1_000));
            Inventory inventory = new Inventory(
                    Map.of(cola, new Stock(new Quantity(10)))
            );
            Promotion twoPlusOne = new Promotion(
                    "콜라 2+1", new Quantity(2), new Quantity(1), START_DATE, END_DATE,
                    new PromotionGroupId("DRINK_2+1_EVENT")
            );
            PromotionCatalog promotionCatalog = new PromotionCatalog(
                    Map.of(cola, twoPlusOne)
            );
            StorageService storageService = new StorageService();

            Cart cart = new Cart();
            cart.addItem(cola, new Quantity(3));

            CheckoutService checkoutService = new CheckoutService(inventory, promotionCatalog, storageService);

            CheckoutResult result = checkoutService.checkout(cart, OUT_OF_EVENT_DATE);

            assertThat(result.getTotalPrice()).isEqualTo(new Money(3_000));
        }
    }

    @Nested
    @DisplayName("여러 상품 결제 시")
    class MultipleProductsCheckoutTest {

        @Test
        @DisplayName("프로모션 상품과 일반 상품이 함께 있으면 각각 규칙에 맞게 합산된다")
        void checkoutWithMixedProducts() {
            Product cola = new Product("콜라", new Money(1_000));
            Product snack = new Product("과자", new Money(1_500));

            Inventory inventory = new Inventory(
                    Map.of(
                            cola, new Stock(new Quantity(10)),
                            snack, new Stock(new Quantity(10))
                    )
            );

            Promotion colaTwoPlusOne = new Promotion(
                    "콜라 2+1", new Quantity(2), new Quantity(1), START_DATE, END_DATE,
                    new PromotionGroupId("DRINK_2+1_EVENT")
            );
            PromotionCatalog promotionCatalog = new PromotionCatalog(
                    Map.of(cola, colaTwoPlusOne)
            );
            StorageService storageService = new StorageService();

            Cart cart = new Cart();
            cart.addItem(cola, new Quantity(3));
            cart.addItem(snack, new Quantity(2));

            CheckoutService checkoutService = new CheckoutService(inventory, promotionCatalog, storageService);

            CheckoutResult result = checkoutService.checkout(cart, IN_EVENT_DATE);

            assertThat(result.getTotalPrice()).isEqualTo(new Money(5_000));
        }

        @Test
        @DisplayName("같은 그룹의 2+1 프로모션 상품을 섞어서 사면 가장 싼 상품이 무료가 된다")
        void checkoutWithCrossTwoPlusOnePromotion() {
            Product cola = new Product("콜라", new Money(1_500));
            Product cider = new Product("사이다", new Money(1_000));

            Inventory inventory = new Inventory(
                    Map.of(
                            cola, new Stock(new Quantity(10)),
                            cider, new Stock(new Quantity(10))
                    )
            );

            PromotionGroupId groupId = new PromotionGroupId("DRINK_2+1_EVENT");

            Promotion colaTwoPlusOne = new Promotion(
                    "탄산 2+1", new Quantity(2), new Quantity(1), START_DATE, END_DATE, groupId
            );
            Promotion ciderTwoPlusOne = new Promotion(
                    "탄산 2+1", new Quantity(2), new Quantity(1), START_DATE, END_DATE, groupId
            );

            PromotionCatalog promotionCatalog = new PromotionCatalog(
                    Map.of(
                            cola, colaTwoPlusOne,
                            cider, ciderTwoPlusOne
                    )
            );
            StorageService storageService = new StorageService();

            Cart cart = new Cart();
            cart.addItem(cola, new Quantity(2));
            cart.addItem(cider, new Quantity(1));

            CheckoutService checkoutService = new CheckoutService(inventory, promotionCatalog, storageService);

            CheckoutResult result = checkoutService.checkout(cart, IN_EVENT_DATE);

            assertThat(result.getTotalPrice()).isEqualTo(new Money(3_000));
        }
    }

    @Nested
    @DisplayName("보관소 연동 결제 테스트")
    class StorageIntegrationTest {

        @Test
        @DisplayName("재고가 부족하면 가져갈 수 있는 만큼만 수령하고 나머지는 보관소에 저장된다")
        void checkoutWithInsufficientStockStoresItems() {
            Product cola = new Product("콜라", new Money(1_000));
            Inventory inventory = new Inventory(
                    Map.of(cola, new Stock(new Quantity(1)))
            );
            Promotion twoPlusOne = new Promotion(
                    "2+1행사", new Quantity(2), new Quantity(1), START_DATE, END_DATE,
                    new PromotionGroupId("DRINK_2+1_EVENT")
            );
            PromotionCatalog catalog = new PromotionCatalog(Map.of(cola, twoPlusOne));
            StorageService storageService = new StorageService();

            CheckoutService checkoutService = new CheckoutService(inventory, catalog, storageService);

            Cart cart = new Cart();
            cart.addItem(cola, new Quantity(3));

            CheckoutResult result = checkoutService.checkout(cart, IN_EVENT_DATE);

            assertThat(result.getTotalPrice()).isEqualTo(new Money(2_000));
            assertThat(inventory.getStock(cola).getQuantity()).isEqualTo(new Quantity(0));

            List<StoredItem> storedItems = storageService.getStoredItems();
            assertThat(storedItems).hasSize(1);
            assertThat(storedItems.get(0).getQuantity()).isEqualTo(new Quantity(2));
        }
    }
}
