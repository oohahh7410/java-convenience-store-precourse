package store.infrastructure;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProductLoader 상품 파싱 테스트")
class ProductLoaderTest {

    private final ProductLoader productLoader = new ProductLoader();

    @Nested
    @DisplayName("상품 파일 내용을 파싱할 때")
    class ParseTest {

        @Test
        @DisplayName("헤더를 제외한 각 줄을 ProductDto로 변환한다")
        void parseProducts() {
            String content = """
                    name,price,quantity,promotion
                    콜라,1000,10,콜라 2+1
                    사이다,900,5,null
                    """;

            List<ProductDto> products = productLoader.parse(content);

            assertThat(products).hasSize(2);

            ProductDto cola = products.get(0);
            assertThat(cola.getName()).isEqualTo("콜라");
            assertThat(cola.getPrice()).isEqualTo(1_000);
            assertThat(cola.getQuantity()).isEqualTo(10);
            assertThat(cola.getPromotionName()).isEqualTo("콜라 2+1");

            ProductDto cider = products.get(1);
            assertThat(cider.getName()).isEqualTo("사이다");
            assertThat(cider.getPrice()).isEqualTo(900);
            assertThat(cider.getQuantity()).isEqualTo(5);
            assertThat(cider.getPromotionName()).isNull();
        }

        @Test
        @DisplayName("빈 줄이나 공백 줄은 무시한다")
        void ignoreEmptyLines() {
            String content = """
                    name,price,quantity,promotion
                    
                    콜라,1000,10,콜라 2+1
                    
                    """;

            List<ProductDto> products = productLoader.parse(content);

            assertThat(products).hasSize(1);
            assertThat(products.get(0).getName()).isEqualTo("콜라");
        }
    }
}
