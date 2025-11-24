package store.view;

import camp.nextstep.edu.missionutils.Console;

public class InputView {

    private static final String PURCHASE_ITEMS_MESSAGE =
            "구매하실 상품명과 수량을 입력해 주세요. (예: 사이다-2, 감자칩-1)";

    private static final String YES_NO_FORMAT = "%s (Y/N)";
    private static final String RECEIVE_QUANTITY_FORMAT =
            "%s을(를) %d개 구매하셨습니다. 지금 몇 개를 가져가시겠습니까? (0~%d)";

    public String readMainCommand() {
        System.out.println("===== W 편의점 =====");
        System.out.println("명령을 입력해 주세요.");
        System.out.println(" - '폐기' 입력 시 폐기 등록 모드로 전환됩니다.");
        System.out.println(" - '종료' 입력 시 프로그램을 종료합니다.");
        System.out.println(" - 그 외 값을 입력하면 결제 모드로 이동합니다.");
        System.out.println("====================");

        String input = Console.readLine();
        if (input == null || input.isBlank()) {
            return "";
        }
        return input.trim();
    }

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
            if ("Y".equals(input)) return true;
            if ("N".equals(input)) return false;
            System.out.println("[ERROR] Y 또는 N만 입력 가능합니다. 다시 입력해 주세요.");
        }
    }

    public int readPickupQuantity(String productName, int purchaseCount) {
        while (true) {
            System.out.println(String.format(
                    RECEIVE_QUANTITY_FORMAT, productName, purchaseCount, purchaseCount));

            String input = Console.readLine();
            validateInput(input);

            int value = parseQuantity(input);
            if (value < 0 || value > purchaseCount) {
                System.out.println("[ERROR] 실수령 수량은 0개 이상, 구매 수량 이하로 입력해 주세요.");
                continue;
            }
            return value;
        }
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

    public String readDisposalProductName() {
        System.out.println("폐기할 상품명을 입력하세요: ");
        String input = Console.readLine();
        validateInput(input);
        return input.trim();
    }

    public int readDisposalQuantity() {
        System.out.println("폐기할 수량을 입력하세요: ");
        String input = Console.readLine();
        validateInput(input);
        return parseQuantity(input);
    }
}
