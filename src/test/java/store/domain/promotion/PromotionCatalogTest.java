package store.domain.promotion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PromotionCatalog 도메인 테스트")
class PromotionCatalogTest {

    private static final LocalDate START_DATE = LocalDate.of(2024, 1, 1);
    private static final LocalDate END_DATE = LocalDate.of(2024, 12, 31);

    @Nested
    @DisplayName("PromotionCatalog 생성 시")
    class CreateTest {

        @Test
        @DisplayName("상품-프로모션 매핑으로 Catalog를 생성할 수 있다")
        void createSuccess() {
            Product cola = new Product("콜라", new Money(1000));
            Promotion promotion = createTwoPlusOnePromotion();

            PromotionCatalog catalog = new PromotionCatalog(Map.of(cola, promotion));

            Optional<Promotion> found = catalog.findPromotion(cola);
            assertThat(found).contains(promotion);
        }

        @Test
        @DisplayName("매핑이 null이면 예외가 발생한다")
        void createFailNullMap() {
            assertThatThrownBy(() -> new PromotionCatalog(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    @Nested
    @DisplayName("프로모션 조회 시")
    class FindPromotionTest {

        @Test
        @DisplayName("해당 상품에 매핑된 프로모션이 있으면 반환한다")
        void findPromotionSuccess() {
            Product cola = new Product("콜라", new Money(1000));
            Promotion promotion = createTwoPlusOnePromotion();
            PromotionCatalog catalog = new PromotionCatalog(Map.of(cola, promotion));

            Optional<Promotion> result = catalog.findPromotion(cola);

            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(promotion);
        }

        @Test
        @DisplayName("해당 상품에 프로모션이 없으면 비어있는 Optional을 반환한다")
        void findNoPromotion() {
            Product cola = new Product("콜라", new Money(1000));
            Product snack = new Product("과자", new Money(1500));
            Promotion promotion = createTwoPlusOnePromotion();
            PromotionCatalog catalog = new PromotionCatalog(Map.of(cola, promotion));

            Optional<Promotion> result = catalog.findPromotion(snack);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("상품이 null이면 예외가 발생한다")
        void findFailProductNull() {
            Product cola = new Product("콜라", new Money(1000));
            Promotion promotion = createTwoPlusOnePromotion();
            PromotionCatalog catalog = new PromotionCatalog(Map.of(cola, promotion));

            assertThatThrownBy(() -> catalog.findPromotion(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }

    private Promotion createTwoPlusOnePromotion() {
        return new Promotion("2+1행사", new Quantity(2), new Quantity(1), START_DATE, END_DATE);
    }
}