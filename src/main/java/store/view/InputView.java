package store.view;

import camp.nextstep.edu.missionutils.Console;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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
        System.out.println(" - '이벤트' 입력 시 수요 이벤트 등록/목록 확인 모드로 전환됩니다.");
        System.out.println(" - '종료' 입력 시 프로그램을 종료합니다.");
        System.out.println(" - 그 외 값을 입력하면 결제 모드로 이동합니다.");
        System.out.println("====================");

        String input = Console.readLine();
        validateInput(input);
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

            int value = parseInt(input, "[ERROR] 수량은 숫자여야 합니다.");
            if (value < 0 || value > purchaseCount) {
                System.out.println("[ERROR] 실수령 수량은 0개 이상, 구매 수량 이하로 입력해 주세요.");
                continue;
            }
            return value;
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
        return parseInt(input, "[ERROR] 수량은 숫자여야 합니다.");
    }

    public String readDemandEventName() {
        System.out.println("수요 이벤트 이름을 입력하세요 (예: 손흥민 경기): ");
        String input = Console.readLine();
        validateInput(input);
        return input.trim();
    }

    public LocalDate readDemandEventDate() {
        while (true) {
            System.out.println("이벤트 날짜를 입력하세요 (예: 2024-05-20): ");
            String input = Console.readLine();
            validateInput(input);
            try {
                return LocalDate.parse(input.trim());
            } catch (DateTimeParseException e) {
                System.out.println("[ERROR] 날짜 형식이 올바르지 않습니다. 예: 2024-05-20");
            }
        }
    }

    public int readDemandEventChangeRate() {
        while (true) {
            System.out.println("해당 날의 매출 변화율을 입력하세요 (예: 30, -20): ");
            String input = Console.readLine();
            validateInput(input);
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] 변화율은 숫자여야 합니다. 예: 30, -20");
            }
        }
    }

    public String readDemandEventNote() {
        System.out.println("이 날 매출이 달라진 이유를 메모로 남겨 주세요: ");
        String input = Console.readLine();
        validateInput(input);
        return input.trim();
    }

    public int readDemandEventNotifyDaysBefore() {
        while (true) {
            System.out.println("이벤트 며칠 전부터 알림을 받을까요? (예: 2)");

            String input = Console.readLine();
            validateInput(input);
            try {
                int days = Integer.parseInt(input.trim());
                if (days < 0) {
                    System.out.println("[ERROR] 0 이상의 숫자를 입력하세요.");
                    continue;
                }
                return days;
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] 숫자를 입력하세요.");
            }
        }
    }

    private void validateInput(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 입력값은 비어있을 수 없습니다.");
        }
    }

    private int parseInt(String input, String errorMessage) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
