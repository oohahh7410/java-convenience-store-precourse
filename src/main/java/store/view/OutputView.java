package store.view;

import store.domain.cart.Cart;
import store.domain.cart.CartItem;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.event.DemandEvent;
import store.domain.inventory.Inventory;
import store.domain.inventory.Stock;
import store.domain.product.Product;
import store.domain.storage.StoredItem;
import store.service.checkout.CheckoutResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OutputView {

    private static final String DIVIDER = "==============================";
    private static final String DONATION_MESSAGE_FORMAT = "사회 공헌(기부) 누적 금액: %,d원";

    private static final String WELCOME_MESSAGE = "안녕하세요. W편의점입니다.";
    private static final String INVENTORY_HEADER_MESSAGE = "현재 보유하고 있는 상품입니다.";

    private static final String RECEIPT_HEADER = "=========== W 편의점 영수증 ===========";
    private static final String RECEIPT_FOOTER = "=====================================";

    public void printWelcome(Inventory inventory) {
        System.out.println();
        System.out.println(WELCOME_MESSAGE);
        System.out.println(INVENTORY_HEADER_MESSAGE);
        System.out.println();

        Map<Product, Stock> allStocks = inventory.getAllStocks();

        Map<String, List<Map.Entry<Product, Stock>>> groups = new LinkedHashMap<>();
        for (Map.Entry<Product, Stock> entry : allStocks.entrySet()) {
            Product product = entry.getKey();
            String category = categorize(product);

            groups.computeIfAbsent(category, k -> new ArrayList<>()).add(entry);
        }

        for (List<Map.Entry<Product, Stock>> entries : groups.values()) {
            entries.sort(Comparator.comparing(e -> e.getKey().getName()));

            for (Map.Entry<Product, Stock> entry : entries) {
                Product product = entry.getKey();
                Stock stock = entry.getValue();

                String stockLabel = formatStockQuantity(stock);
                String promotionLabel = formatPromotionName(product.getPromotionName());

                System.out.printf("- %s %,d원 %s %s%n",
                        product.getName(),
                        product.getPrice().getAmount(),
                        stockLabel,
                        promotionLabel
                );
            }
            System.out.println();
        }
    }

    public void printReceipt(CheckoutResult result, Cart cart) {
        System.out.println();
        System.out.println(RECEIPT_HEADER);
        System.out.printf("%-10s %5s %10s%n", "상품명", "수량", "금액");

        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            int count = item.getQuantity().getCount();
            int unitPrice = product.getPrice().getAmount();
            int linePrice = unitPrice * count;

            System.out.printf("%-10s %5d %,10d원%n",
                    product.getName(),
                    count,
                    linePrice
            );
        }

        System.out.println();
        System.out.println("총 결제 금액");
        System.out.printf("= %,d원%n", result.getTotalPrice().getAmount());
        System.out.println(RECEIPT_FOOTER);

        printStoredItems(result.getStoredItems());
        System.out.println();
    }

    public void printDonationTotal(Money donationAmount) {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println(String.format(DONATION_MESSAGE_FORMAT, donationAmount.getAmount()));
        System.out.println(DIVIDER);
        System.out.println();
    }

    private void printStoredItems(List<StoredItem> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        System.out.println("=========== 보관된 상품 ===========");
        for (StoredItem item : items) {
            System.out.printf("- %s %d개%n",
                    item.getProduct().getName(),
                    item.getQuantity().getCount()
            );
        }
        System.out.println("===================================");
    }

    private String categorize(Product product) {
        String name = product.getName();
        if (name.endsWith("라면") || name.endsWith("면")) {
            return "라면";
        }
        if (name.endsWith("칩")) {
            return "과자";
        }
        if (name.endsWith("삼각김밥")) {
            return "삼각김밥";
        }
        if (name.endsWith("도시락")) {
            return "도시락";
        }
        return "기타";
    }

    private String formatPromotionName(String promotionName) {
        if (promotionName == null || promotionName.isBlank()) {
            return "";
        }
        return "(" + promotionName + ")";
    }

    private String formatStockQuantity(Stock stock) {
        int count = stock.getQuantity().getCount();
        if (count <= 0) {
            return "재고없음";
        }
        return count + "개";
    }

    public void printMainHeader(Money totalChainDonation, Money storeDonation) {
        System.out.println("======= W 편의점 =======");
        System.out.printf("· W 전체 기부액: %,d원%n", totalChainDonation.getAmount());
        System.out.printf("· 현 매장 기부 기여액: %,d원%n", storeDonation.getAmount());
        System.out.println("=======================");
    }

    public void printDisposalList(Map<String, Quantity> disposalItems) {
        System.out.println();
        System.out.println("=========== 폐기 내역 ===========");
        System.out.printf("%-10s %5s%n", "상품명", "수량");

        if (disposalItems.isEmpty()) {
            System.out.println("(등록된 폐기 내역이 없습니다)");
        } else {
            int totalQuantity = 0;
            for (Map.Entry<String, Quantity> entry : disposalItems.entrySet()) {
                String name = entry.getKey();
                int count = entry.getValue().getCount();
                totalQuantity += count;

                System.out.printf("%-10s %5d개%n", name, count);
            }
            System.out.println("-------------------------------");
            System.out.printf("총 폐기 수량: %d개%n", totalQuantity);
        }

        System.out.println("================================");
    }

    public void printDemandAlerts(List<DemandEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        System.out.println();
        System.out.println("===== 수요 레이더 알림 =====");
        for (DemandEvent event : events) {
            System.out.printf("이벤트: %s%n", event.getName());
            System.out.printf("예상 매출 변동: %d%%%n", event.getChangeRate());
            System.out.printf("메모: %s%n", event.getNote());
            System.out.println("------------------------");
        }
        System.out.println("========================");
    }

    public void printEventRegistered(DemandEvent event) {
        System.out.println();
        System.out.println("===== 수요 이벤트 등록 완료 =====");
        System.out.printf("이벤트: %s%n", event.getName());
        System.out.printf("날짜: %s%n", event.getDate());
        System.out.printf("예상 매출 변동: %d%%%n", event.getChangeRate());
        System.out.printf("메모: %s%n", event.getNote());
        System.out.println("================================");
    }
}

