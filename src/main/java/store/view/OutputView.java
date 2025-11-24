package store.view;

import store.domain.cart.Cart;
import store.domain.cart.CartItem;
import store.domain.common.Money;
import store.domain.inventory.Inventory;
import store.domain.inventory.Stock;
import store.domain.product.Product;
import store.domain.storage.StoredItem;
import store.service.checkout.CheckoutResult;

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

        for (Map.Entry<Product, Stock> entry : inventory.getAllStocks().entrySet()) {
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

    public void printReceipt(CheckoutResult result, Cart cart) {
        System.out.println();
        System.out.println(RECEIPT_HEADER);
        System.out.printf("%-10s %4s %10s%n", "상품명", "수량", "금액");

        Map<Product, Integer> freeCounts = result.getFreeItemCounts();

        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            int purchased = item.getQuantity().getCount();
            int free = freeCounts.getOrDefault(product, 0);
            if (free > purchased) {
                free = purchased;
            }
            int paid = purchased - free;

            if (paid > 0) {
                int linePrice = product.getPrice().getAmount() * paid;
                System.out.printf("%-10s %4d %,10d원%n",
                        product.getName(),
                        paid,
                        linePrice
                );
            }

            if (free > 0) {
                System.out.printf("%-10s %4d %10s%n",
                        product.getName(),
                        free,
                        "증정품"
                );
            }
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
}
