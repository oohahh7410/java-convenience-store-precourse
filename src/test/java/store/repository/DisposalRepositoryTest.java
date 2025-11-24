package store.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Quantity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("DisposalRepository 폐기 상품 저장소 테스트")
class DisposalRepositoryTest {

    private final DisposalRepository repository = new DisposalRepository();

    @Test
    @DisplayName("상품명과 수량을 저장하면 폐기 목록에서 조회할 수 있다")
    void saveSingleItem() {
        repository.save("콜라", new Quantity(3));

        Map<String, Quantity> result = repository.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(3));
    }

    @Test
    @DisplayName("같은 상품명을 다시 저장하면 최신 수량으로 갱신된다")
    void saveOverwriteExistingItem() {
        repository.save("콜라", new Quantity(3));
        repository.save("콜라", new Quantity(5));

        Map<String, Quantity> result = repository.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(5));
    }

    @Test
    @DisplayName("상품명이 비어 있으면 예외가 발생한다")
    void throwExceptionWhenProductNameBlank() {
        assertThatThrownBy(() -> repository.save(" ", new Quantity(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("수량이 null이면 예외가 발생한다")
    void throwExceptionWhenQuantityNull() {
        assertThatThrownBy(() -> repository.save("콜라", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }
}
