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
    @DisplayName("[콜라-10] 형태의 단일 상품 입력을 파싱한다")
    void parseSingleItem() {
        String input = "[콜라-10]";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(1);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(10));
    }

    @Test
    @DisplayName("[콜라-10],[사이다-3] 형태의 여러 상품 입력을 파싱한다")
    void parseMultipleItems() {
        String input = "[콜라-10],[사이다-3]";

        Map<String, Quantity> result = parser.parse(input);

        assertThat(result).hasSize(2);
        assertThat(result.get("콜라")).isEqualTo(new Quantity(10));
        assertThat(result.get("사이다")).isEqualTo(new Quantity(3));
    }

    @Test
    @DisplayName("입력이 비어 있으면 예외가 발생한다")
    void throwExceptionWhenInputEmpty() {
        assertThatThrownBy(() -> parser.parse(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("대괄호 형식이 아니면 예외가 발생한다")
    void throwExceptionWhenFormatInvalid() {
        String input = "콜라-10";

        assertThatThrownBy(() -> parser.parse(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("수량이 숫자가 아니면 예외가 발생한다")
    void throwExceptionWhenQuantityNotNumber() {
        String input = "[콜라-abc]";

        assertThatThrownBy(() -> parser.parse(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }
}
