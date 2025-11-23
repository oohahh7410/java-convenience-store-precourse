package store.domain.promotion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PromotionGroupId 도메인 테스트")
class PromotionGroupIdTest {

    @Test
    @DisplayName("유효한 문자열 ID로 PromotionGroupId를 생성할 수 있다")
    void createSuccess() {
        PromotionGroupId groupId = new PromotionGroupId("SOFT_DRINK_2_PLUS_1");

        assertThat(groupId).isNotNull();
    }

    @Test
    @DisplayName("null 또는 빈 ID로는 생성할 수 없다")
    void createFailInvalidId() {
        assertThatThrownBy(() -> new PromotionGroupId(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");

        assertThatThrownBy(() -> new PromotionGroupId("  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("동일한 ID를 가진 두 객체는 동등하다")
    void equalsAndHashCode() {
        PromotionGroupId g1 = new PromotionGroupId("GROUP_A");
        PromotionGroupId g2 = new PromotionGroupId("GROUP_A");

        assertThat(g1).isEqualTo(g2);
        assertThat(g1.hashCode()).isEqualTo(g2.hashCode());
    }

    @Test
    @DisplayName("원시 값(ID)을 조회할 수 있다")
    void getIdValue() {
        PromotionGroupId id = new PromotionGroupId("2+1_EVENT");

        assertThat(id.getId()).isEqualTo("2+1_EVENT");
    }
}