package store.service.checkout;

import store.domain.common.Quantity;

import java.util.LinkedHashMap;
import java.util.Map;

public class CartRequestParser {

    private static final String ITEM_DELIMITER = ",";
    private static final String PART_DELIMITER = "-";
    private static final String WRAPPER_START = "[";
    private static final String WRAPPER_END = "]";

    public Map<String, Quantity> parse(String input) {
        validateNotEmpty(input);

        Map<String, Quantity> result = new LinkedHashMap<>();
        String[] tokens = input.split(ITEM_DELIMITER);

        for (String token : tokens) {
            String trimmedToken = token.trim();
            validateFormat(trimmedToken);

            String content = trimmedToken.substring(1, trimmedToken.length() - 1);
            String[] parts = content.split(PART_DELIMITER);

            if (parts.length != 2) {
                throw new IllegalArgumentException("[ERROR] 올바르지 않은 형식입니다. 예: [상품명-수량]");
            }

            String name = parts[0].trim();
            int quantity = parseQuantity(parts[1].trim());

            result.put(name, new Quantity(quantity));
        }
        return result;
    }

    private void validateNotEmpty(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 구매할 상품을 입력해 주세요.");
        }
    }

    private void validateFormat(String token) {
        if (!token.startsWith(WRAPPER_START) || !token.endsWith(WRAPPER_END)) {
            throw new IllegalArgumentException("[ERROR] 입력 형식은 대괄호 []로 감싸져야 합니다.");
        }
    }

    private int parseQuantity(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("[ERROR] 수량은 숫자여야 합니다.");
        }
    }
}
