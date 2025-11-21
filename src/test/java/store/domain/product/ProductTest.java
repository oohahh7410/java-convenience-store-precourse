package store.domain.product;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import store.domain.common.Money;

import static org.assertj.core.api.Assertions.*;

class ProductTest {

    @Test
    @DisplayName("상품명과 가격으로 Product를 생성할 수 있다")
    void createSuccess() {
        Product product = new Product("콜라", new Money(1000));

        assertThat(product.getName()).isEqualTo("콜라");
        assertThat(product.getPrice()).isEqualTo(new Money(1000));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("상품명이 null이거나, 빈 문자열, 공백만 있으면 예외가 발생한다")
    void createFailInvalidName(String name) {
        assertThatThrownBy(() -> new Product(name, new Money(1000)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("상품 가격이 null이면 예외가 발생한다")
    void createFailNullPrice() {
        assertThatThrownBy(() -> new Product("콜라", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("동일한 상품명과 가격이면 두 Product는 동등하게 취급된다")
    void equalsAndHashCode() {
        Product p1 = new Product("콜라", new Money(1000));
        Product p2 = new Product("콜라", new Money(1000));

        assertThat(p1).isEqualTo(p2);
        assertThat(p1.hashCode()).isEqualTo(p2.hashCode());
    }
}