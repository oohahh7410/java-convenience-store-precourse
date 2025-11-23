package store.controller;

import store.domain.cart.Cart;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.product.Product;
import store.service.checkout.CartRequestParser;
import store.service.checkout.CheckoutResult;
import store.service.checkout.CheckoutService;
import store.view.InputView;
import store.view.OutputView;

import java.time.LocalDate;
import java.util.Map;

public class CheckoutController {

    private final InputView inputView;
    private final OutputView outputView;
    private final Inventory inventory;
    private final CheckoutService checkoutService;
    private final CartRequestParser cartRequestParser;

    public CheckoutController(InputView inputView,
                              OutputView outputView,
                              Inventory inventory,
                              CheckoutService checkoutService,
                              CartRequestParser cartRequestParser) {
        this.inputView = inputView;
        this.outputView = outputView;
        this.inventory = inventory;
        this.checkoutService = checkoutService;
        this.cartRequestParser = cartRequestParser;
    }

    public void run() {
        while (true) {
            try {
                outputView.printWelcome(inventory);

                String purchaseInput = inputView.readPurchaseItems();
                Map<String, Quantity> requests = cartRequestParser.parse(purchaseInput);

                Cart cart = buildCartFrom(requests);

                boolean useStorage = inputView.readYesNo("재고가 부족한 경우 남은 수량을 온라인 보관소에 보관하시겠습니까?");

                CheckoutResult result = checkoutService.checkout(cart, LocalDate.now(), useStorage);

                outputView.printReceipt(result);

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            }

            if (!askKeepShopping()) {
                break;
            }
        }
    }

    private boolean askKeepShopping() {
        while (true) {
            try {
                return inputView.readYesNo("감사합니다. 구매하고 싶은 다른 상품이 있나요?");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private Cart buildCartFrom(Map<String, Quantity> requests) {
        Cart cart = new Cart();
        for (Map.Entry<String, Quantity> entry : requests.entrySet()) {
            String productName = entry.getKey();
            Quantity quantity = entry.getValue();
            Product product = inventory.getProduct(productName);
            cart.addItem(product, quantity);
        }
        return cart;
    }
}
