package store.domain.promotion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import store.domain.common.Quantity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("GiftDecision 도메인 테스트")
class GiftDecisionTest {

    @Nested
    @DisplayName("정책상 무료 수량과 실제 무료 수량으로 생성 시")
    class CreateFromPolicyTest {

        @Test
        @DisplayName("정책상 무료 수량과 실제 무료 수량이 같으면 보관 수량은 0이다")
        void createWhenAllGivenNow() {
            Quantity policyFree = new Quantity(1);
            Quantity actualFree = new Quantity(1);

            GiftDecision decision = GiftDecision.of(policyFree, actualFree);

            assertThat(decision.getFreeNow()).isEqualTo(new Quantity(1));
            assertThat(decision.getKept()).isEqualTo(new Quantity(0));
        }

        @Test
        @DisplayName("실제로 준 무료 수량이 적으면 나머지는 보관 수량으로 기록된다")
        void createWithKeptQuantity() {
            Quantity policyFree = new Quantity(3);
            Quantity actualFree = new Quantity(1);

            GiftDecision decision = GiftDecision.of(policyFree, actualFree);

            assertThat(decision.getFreeNow()).isEqualTo(new Quantity(1));
            assertThat(decision.getKept()).isEqualTo(new Quantity(2));
        }

        @Test
        @DisplayName("실제로 준 무료 수량이 정책상 무료 수량보다 크면 예외가 발생한다")
        void createFailWhenActualGreaterThanPolicy() {
            Quantity policyFree = new Quantity(1);
            Quantity actualFree = new Quantity(2);

            assertThatThrownBy(() -> GiftDecision.of(policyFree, actualFree))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("정책상 무료 수량이 null이면 예외가 발생한다")
        void createFailPolicyNull() {
            Quantity actualFree = new Quantity(1);

            assertThatThrownBy(() -> GiftDecision.of(null, actualFree))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }

        @Test
        @DisplayName("실제 무료 수량이 null이면 예외가 발생한다")
        void createFailActualNull() {
            Quantity policyFree = new Quantity(1);

            assertThatThrownBy(() -> GiftDecision.of(policyFree, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("[ERROR]");
        }
    }
}
