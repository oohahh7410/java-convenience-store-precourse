package store.domain.promotion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PromotionCatalogTest {

    private static final LocalDate START_DATE = LocalDate.of(2023, 1, 1);
    private static final LocalDate END_DATE = LocalDate.of(2023, 12, 31);

    @Test
    @DisplayName("상품에 프로모션을 추가하고 조회할 수 있다")
    void addAndFindPromotion() {
        PromotionCatalog catalog = new PromotionCatalog(new HashMap<>());
        Product cola = new Product("콜라", new Money(1000));
        Promotion promotion = createPromotion("탄산2+1");

        catalog.addPromotion(cola, promotion);

        Optional<Promotion> result = catalog.findPromotion(cola);
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("탄산2+1");
    }

    @Test
    @DisplayName("등록되지 않은 상품의 프로모션을 조회하면 빈 Optional을 반환한다")
    void findPromotion_NotFound() {
        PromotionCatalog catalog = new PromotionCatalog(new HashMap<>());
        Product cider = new Product("사이다", new Money(1000));

        Optional<Promotion> result = catalog.findPromotion(cider);
        assertThat(result).isEmpty();
    }

    private Promotion createPromotion(String name) {
        return new Promotion(
                name,
                new Quantity(2),
                new Quantity(1),
                START_DATE,
                END_DATE,
                new PromotionGroupId(name)
        );
    }
}
