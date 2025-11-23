package store.view;

import java.util.Scanner;

public class InputView {

    private static final String DISPOSAL_PRODUCT_NAME_MESSAGE = "폐기할 상품명을 입력하세요: ";
    private static final String DISPOSAL_QUANTITY_MESSAGE = "폐기할 수량을 입력하세요: ";

    private final Scanner scanner = new Scanner(System.in);

    public String readDisposalProductName() {
        System.out.print(DISPOSAL_PRODUCT_NAME_MESSAGE);
        String input = scanner.nextLine().trim();
        validateInput(input);
        return input;
    }

    public int readDisposalQuantity() {
        System.out.print(DISPOSAL_QUANTITY_MESSAGE);
        String input = scanner.nextLine().trim();
        validateInput(input);
        return parseQuantity(input);
    }

    private void validateInput(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 입력값은 비어있을 수 없습니다.");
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
