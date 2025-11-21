package store.domain.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {

    @Test
    @DisplayName("0원 이상의 값으로 Money를 생성할 수 있다")
    void create_nonNegative() {
        Money money = new Money(1000);

        assertThat(money).isNotNull();
        assertThat(money.getAmount()).isEqualTo(1000);
    }

    @Test
    @DisplayName("음수 금액으로는 Money를 생성할 수 없다")
    void create_negative_throwsException() {
        assertThatThrownBy(() -> new Money(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("두 Money를 더할 수 있다")
    void plus() {
        Money a = new Money(1000);
        Money b = new Money(2000);

        Money result = a.plus(b);

        assertThat(result.getAmount()).isEqualTo(3000);
    }

    @Test
    @DisplayName("두 Money를 뺄 수 있고, 결과가 음수면 예외가 발생한다")
    void minus() {
        Money a = new Money(3000);
        Money b = new Money(1000);

        Money result = a.minus(b);
        assertThat(result.getAmount()).isEqualTo(2000);

        // 1000 - 3000 = -2000 (예외 발생해야 함)
        assertThatThrownBy(() -> b.minus(a))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("Money에 정수를 곱할 수 있다")
    void multiply() {
        Money money = new Money(1000);

        Money result = money.multiply(3);

        assertThat(result.getAmount()).isEqualTo(3000);
    }

    @Test
    @DisplayName("동일 금액의 Money는 동등하게 비교된다")
    void equalsAndHashCode() {
        Money a = new Money(1000);
        Money b = new Money(1000);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}