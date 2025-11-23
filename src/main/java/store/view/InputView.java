package store.view;

import camp.nextstep.edu.missionutils.Console;

public class InputView {

    private static final String PURCHASE_ITEMS_MESSAGE = "구매하실 상품명과 수량을 입력해 주세요. (예: [사이다-2],[감자칩-1])";
    private static final String YES_NO_FORMAT = "%s (Y/N)";
    private static final String DISPOSAL_PRODUCT_NAME_MESSAGE = "폐기할 상품명을 입력하세요: ";
    private static final String DISPOSAL_QUANTITY_MESSAGE = "폐기할 수량을 입력하세요: ";

    public String readPurchaseItems() {
        System.out.println(PURCHASE_ITEMS_MESSAGE);
        String input = Console.readLine();
        validateInput(input);
        return input.trim();
    }

    public boolean readYesNo(String message) {
        System.out.println(String.format(YES_NO_FORMAT, message));
        while (true) {
            String input = Console.readLine().trim().toUpperCase();
            if ("Y".equals(input)) {
                return true;
            }
            if ("N".equals(input)) {
                return false;
            }
            System.out.println("[ERROR] Y 또는 N만 입력 가능합니다. 다시 입력해 주세요.");
        }
    }

    public String readDisposalProductName() {
        System.out.println(DISPOSAL_PRODUCT_NAME_MESSAGE);
        String input = Console.readLine();
        validateInput(input);
        return input.trim();
    }

    public int readDisposalQuantity() {
        System.out.println(DISPOSAL_QUANTITY_MESSAGE);
        String input = Console.readLine();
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
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("[ERROR] 수량은 숫자여야 합니다.");
        }
    }
}
