package store.service.checkout;

import store.domain.common.Quantity;

import java.util.LinkedHashMap;
import java.util.Map;

public class CartRequestParser {

    private static final String PART_DELIMITER = "-";

    public Map<String, Quantity> parse(String input) {
        validateNotEmpty(input);

        String normalized = normalize(input);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("[ERROR] 구매할 상품을 입력해 주세요.");
        }

        String[] tokens = normalized.split(" ");
        Map<String, Quantity> result = new LinkedHashMap<>();

        int index = 0;
        while (index < tokens.length) {
            String token = tokens[index];

            String name;
            int quantity;

            if (token.contains(PART_DELIMITER)) {
                String[] parts = token.split(PART_DELIMITER);
                if (parts.length != 2) {
                    throw new IllegalArgumentException("[ERROR] 올바르지 않은 형식입니다. 예: 사이다-2, 감자칩-1");
                }

                name = parts[0].trim();
                validateName(name);
                quantity = parseQuantity(parts[1].trim());
                index += 1;

            } else {
                if (index + 1 >= tokens.length) {
                    throw new IllegalArgumentException("[ERROR] 수량이 누락된 상품이 있습니다: " + token);
                }

                name = token.trim();
                validateName(name);
                quantity = parseQuantity(tokens[index + 1].trim());
                index += 2;
            }

            if (quantity <= 0) {
                throw new IllegalArgumentException("[ERROR] 수량은 1 이상이어야 합니다: " + name);
            }

            result.put(name, new Quantity(quantity));
        }

        return result;
    }

    private void validateNotEmpty(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 구매할 상품을 입력해 주세요.");
        }
    }

    private void validateName(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 상품명은 비어 있을 수 없습니다.");
        }
    }

    private String normalize(String input) {
        String normalized = input
                .replace(",", " ")
                .trim()
                .replaceAll("\\s+", " ");
        return normalized;
    }

    private int parseQuantity(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("[ERROR] 수량은 숫자여야 합니다.");
        }
    }
}
