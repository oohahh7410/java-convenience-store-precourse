package store.domain.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class QuantityTest {

    @Test
    @DisplayName("0 이상의 정수로 Quantity를 생성할 수 있다")
    void create_nonNegative() {
        Quantity q = new Quantity(5);

        assertThat(q).isNotNull();
        assertThat(q.getCount()).isEqualTo(5); // getValue -> getCount
    }

    @Test
    @DisplayName("음수 값으로는 Quantity를 생성할 수 없다")
    void create_negative_throwsException() {
        assertThatThrownBy(() -> new Quantity(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("두 Quantity를 더할 수 있다")
    void plus() { // add -> plus
        Quantity a = new Quantity(3);
        Quantity b = new Quantity(4);

        Quantity result = a.plus(b);

        assertThat(result.getCount()).isEqualTo(7);
    }

    @Test
    @DisplayName("두 Quantity를 뺄 수 있으며, 결과가 음수면 예외가 발생한다")
    void minus() { // subtract -> minus
        Quantity a = new Quantity(10);
        Quantity b = new Quantity(3);

        Quantity result = a.minus(b);
        assertThat(result.getCount()).isEqualTo(7);

        assertThatThrownBy(() -> b.minus(a))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("Quantity에 정수를 곱할 수 있다")
    void multiply() {
        Quantity q = new Quantity(4);

        Quantity result = q.multiply(3);

        assertThat(result.getCount()).isEqualTo(12);
    }

    @Test
    @DisplayName("동일한 값의 Quantity는 동등하게 비교된다")
    void equalsAndHashCode() {
        Quantity a = new Quantity(5);
        Quantity b = new Quantity(5);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}