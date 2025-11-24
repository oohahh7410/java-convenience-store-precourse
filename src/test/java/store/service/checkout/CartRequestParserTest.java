package store.service.checkout;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Quantity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("CartRequestParser 구매 요청 파서 테스트")
class CartRequestParserTest {

    private final CartRequestParser parser = new CartRequestParser();

    @Test
    @DisplayName("이름-수량 형식의 단일 상품 입력을 파싱한다")
    void parseSingleItemWithHyphen() {
        String input = "콜라-10";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(1);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(10));
    }

    @Test
    @DisplayName("이름-수량 형식의 여러 상품을 콤마로 구분해 파싱한다")
    void parseMultipleItemsWithCommaAndHyphen() {
        String input = "콜라-10, 사이다-3";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(2);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(10));
        assertThat(result.get("사이다")).isEqualTo(new Quantity(3));
    }

    @Test
    @DisplayName("이름-수량 형식의 여러 상품을 공백으로 구분해 파싱한다")
    void parseMultipleItemsWithSpaceAndHyphen() {
        String input = "콜라-10 사이다-3";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(2);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(10));
        assertThat(result.get("사이다")).isEqualTo(new Quantity(3));
    }

    @Test
    @DisplayName("이름 수량 형식의 여러 상품을 공백으로 구분해 파싱한다")
    void parseMultipleItemsWithNameAndQuantity() {
        String input = "콜라 2 사이다 1";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(2);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(2));
        assertThat(result.get("사이다")).isEqualTo(new Quantity(1));
    }

    @Test
    @DisplayName("이름 수량 형식의 여러 상품을 콤마와 공백 혼합으로 파싱한다")
    void parseMultipleItemsWithNameAndQuantityAndComma() {
        String input = "사이다 2, 식혜 1";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(2);
        assertThat(result.get("사이다")).isEqualTo(new Quantity(2));
        assertThat(result.get("식혜")).isEqualTo(new Quantity(1));
    }

    @Test
    @DisplayName("이름-수량과 이름 수량 형식이 혼합된 입력을 파싱한다")
    void parseMixedPatterns() {
        String input = "콜라-2, 사이다 1";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(2);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(2));
        assertThat(result.get("사이다")).isEqualTo(new Quantity(1));
    }

    @Test
    @DisplayName("입력이 비어 있으면 예외가 발생한다")
    void throwExceptionWhenInputEmpty() {
        assertThatThrownBy(() -> parser.parse(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("수량이 누락된 상품이 있으면 예외가 발생한다")
    void throwExceptionWhenQuantityMissing() {
        String input = "콜라 사이다-1";

        assertThatThrownBy(() -> parser.parse(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("수량이 숫자가 아니면 예외가 발생한다")
    void throwExceptionWhenQuantityNotNumber() {
        String input = "콜라-abc";

        assertThatThrownBy(() -> parser.parse(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }
}
