package store.infrastructure;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ProductLoader {

    private static final String COMMA = ",";
    private static final String NO_PROMOTION = "null";
    private static final int NAME_INDEX = 0;
    private static final int PRICE_INDEX = 1;
    private static final int QUANTITY_INDEX = 2;
    private static final int PROMOTION_INDEX = 3;

    public List<ProductDto> parse(String content) {
        return Arrays.stream(content.split("\n"))
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("name"))
                .map(this::parseLine)
                .collect(Collectors.toList());
    }

    private ProductDto parseLine(String line) {
        String[] parts = line.split(COMMA);
        String name = parts[NAME_INDEX];
        int price = Integer.parseInt(parts[PRICE_INDEX]);
        int quantity = Integer.parseInt(parts[QUANTITY_INDEX]);
        String promotionName = parsePromotionName(parts[PROMOTION_INDEX]);

        return new ProductDto(name, price, quantity, promotionName);
    }

    private String parsePromotionName(String promotionName) {
        if (NO_PROMOTION.equals(promotionName)) {
            return null;
        }
        return promotionName;
    }
}