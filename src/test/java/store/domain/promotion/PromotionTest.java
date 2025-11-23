package store.domain.promotion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Quantity;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Promotion 도메인 테스트")
class PromotionTest {

    private static final LocalDate START_DATE = LocalDate.of(2024, 1, 1);
    private static final LocalDate END_DATE = LocalDate.of(2024, 12, 31);

    private Promotion createTwoPlusOnePromotion() {
        return new Promotion(
                "2+1행사",
                new Quantity(2),
                new Quantity(1),
                START_DATE,
                END_DATE,
                new PromotionGroupId("2+1_EVENT")
        );
    }

    @Nested
    @DisplayName("Promotion 생성 및 검증")
    class CreateTest {

        @Test
        @DisplayName("이름, N+M 규칙, 기간, 그룹 ID로 프로모션을 생성한다")
        void createSuccess() {
            Promotion promotion = createTwoPlusOnePromotion();

            assertThat(promotion.getName()).isEqualTo("2+1행사");
            assertThat(promotion.isActive(START_DATE)).isTrue();
        }

        @Test
        @DisplayName("구매 조건이나 증정 수량이 0개면 예외가 발생한다")
        void createFailInvalidQuantity() {
            assertThatThrownBy(() -> new Promotion(
                    "잘못된행사",
                    new Quantity(0),
                    new Quantity(1),
                    START_DATE,
                    END_DATE,
                    new PromotionGroupId("INVALID_GROUP")
            ))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("프로모션 생성 시 그룹 ID를 주입받고 확인할 수 있다")
        void createWithGroupId() {
            Promotion promotion = createTwoPlusOnePromotion();

            assertThat(promotion.getGroupId().getId()).isEqualTo("2+1_EVENT");
        }

        @Test
        @DisplayName("같은 그룹 ID를 가진 프로모션은 같은 그룹으로 판단한다")
        void isSameGroup() {
            Promotion first = createTwoPlusOnePromotion();
            Promotion second = new Promotion(
                    "다른이름 같은그룹",
                    new Quantity(2),
                    new Quantity(1),
                    START_DATE,
                    END_DATE,
                    new PromotionGroupId("2+1_EVENT")
            );

            assertThat(first.isSameGroup(second)).isTrue();
        }
    }

    @Nested
    @DisplayName("기간 확인 로직")
    class PeriodTest {
        @Test
        @DisplayName("행사 기간 내의 날짜면 true를 반환한다")
        void isActiveTrue() {
            Promotion promotion = createTwoPlusOnePromotion();
            assertThat(promotion.isActive(START_DATE)).isTrue();
            assertThat(promotion.isActive(END_DATE)).isTrue();
        }

        @Test
        @DisplayName("행사 기간이 아니면 false를 반환한다")
        void isActiveFalse() {
            Promotion promotion = createTwoPlusOnePromotion();
            assertThat(promotion.isActive(START_DATE.minusDays(1))).isFalse();
            assertThat(promotion.isActive(END_DATE.plusDays(1))).isFalse();
        }
    }

    @Nested
    @DisplayName("증정 수량 계산")
    class CalculateTest {
        @Test
        @DisplayName("재고가 충분하면 2+1 규칙대로 1개를 무료로 준다")
        void calculateSuccess() {
            Promotion promotion = createTwoPlusOnePromotion();
            Quantity buy = new Quantity(3);
            Quantity stock = new Quantity(10);
            assertThat(promotion.calculateFreeQuantity(buy, stock)).isEqualTo(new Quantity(1));
        }

        @Test
        @DisplayName("재고가 부족하면 세트를 못 맞추므로 무료 증정은 0개다")
        void calculateFailInsufficientStock() {
            Promotion promotion = createTwoPlusOnePromotion();
            Quantity buy = new Quantity(3);
            Quantity stock = new Quantity(1);
            assertThat(promotion.calculateFreeQuantity(buy, stock)).isEqualTo(new Quantity(0));
        }

        @Test
        @DisplayName("재고와 상관없이 구매 수량만으로 최대 증정 가능 수량을 계산한다")
        void calculateMaxFreeQuantity() {
            Promotion promotion = createTwoPlusOnePromotion();
            Quantity buy = new Quantity(3);
            Quantity free = promotion.calculateMaxFreeQuantity(buy);
            assertThat(free).isEqualTo(new Quantity(1));
        }
    }
}
