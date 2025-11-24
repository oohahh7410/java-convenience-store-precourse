package store.controller;

import store.domain.cart.Cart;
import store.domain.cart.CartItem;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.product.Product;
import store.domain.promotion.Promotion;
import store.domain.promotion.PromotionCatalog;
import store.domain.promotion.PromotionGroupId;
import store.service.checkout.CartRequestParser;
import store.service.checkout.CheckoutResult;
import store.service.checkout.CheckoutService;
import store.view.InputView;
import store.view.OutputView;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class CheckoutController {

    private final InputView inputView;
    private final OutputView outputView;
    private final Inventory inventory;
    private final CheckoutService checkoutService;
    private final CartRequestParser cartRequestParser;
    private final PromotionCatalog promotionCatalog;

    public CheckoutController(InputView inputView,
                              OutputView outputView,
                              Inventory inventory,
                              CheckoutService checkoutService,
                              CartRequestParser cartRequestParser,
                              PromotionCatalog promotionCatalog) {
        this.inputView = inputView;
        this.outputView = outputView;
        this.inventory = inventory;
        this.checkoutService = checkoutService;
        this.cartRequestParser = cartRequestParser;
        this.promotionCatalog = promotionCatalog;
    }

    public void run() {
        while (true) {
            try {
                outputView.printWelcome(inventory);

                String purchaseInput = inputView.readPurchaseItems();
                Map<String, Quantity> requests = cartRequestParser.parse(purchaseInput);

                Cart cart = buildCartFrom(requests);

                Map<Product, Quantity> receiveQuantities = readReceiveQuantities(cart);

                boolean useStorage = inputView.readYesNo("재고가 부족한 경우 남은 수량을 온라인 보관소에 보관하시겠습니까?");

                CheckoutResult result = checkoutService.checkout(cart, LocalDate.now(), useStorage, receiveQuantities);

                outputView.printReceipt(result, cart);

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            }

            if (!askKeepShopping()) {
                break;
            }
        }
    }

    private Map<Product, Quantity> readReceiveQuantities(Cart cart) {
        while (true) {
            Map<Product, Quantity> pickupRequests = new LinkedHashMap<>();
            Map<PromotionGroupId, Integer> groupPickupSum = new HashMap<>();
            Map<Product, PromotionGroupId> productGroupMap = new HashMap<>();

            for (CartItem item : cart.getItems()) {
                Product product = item.getProduct();
                int totalCount = item.getQuantity().getCount();

                int pickupCount = inputView.readPickupQuantity(product.getName(), totalCount);
                pickupRequests.put(product, new Quantity(pickupCount));

                Optional<Promotion> promotion = promotionCatalog.findPromotion(product);
                PromotionGroupId groupId = null;
                if (promotion.isPresent() && promotion.get().isActive(LocalDate.now())) {
                    groupId = promotion.get().getGroupId();
                }

                productGroupMap.put(product, groupId);

                if (groupId != null) {
                    groupPickupSum.put(groupId, groupPickupSum.getOrDefault(groupId, 0) + pickupCount);
                }
            }

            if (isValidRequests(cart, pickupRequests, productGroupMap, groupPickupSum)) {
                return pickupRequests;
            }

            System.out.println("[ERROR] 수령 규칙을 다시 확인해 주세요. (일반 상품은 필수 수령, 프로모션 대상 상품은 같은 그룹 합계 1개 이상)");
        }
    }

    private boolean isValidRequests(Cart cart, Map<Product, Quantity> pickupRequests,
                                    Map<Product, PromotionGroupId> productGroupMap,
                                    Map<PromotionGroupId, Integer> groupPickupSum) {
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            int pickup = pickupRequests.get(product).getCount();
            PromotionGroupId groupId = productGroupMap.get(product);

            if (groupId == null) {
                if (pickup == 0) {
                    System.out.printf("[ERROR] %s는(은) 프로모션 대상이 아니므로 최소 1개는 수령해야 합니다.%n", product.getName());
                    return false;
                }
                continue;
            }

            if (groupPickupSum.getOrDefault(groupId, 0) == 0) {
                System.out.printf("[ERROR] %s가(이) 포함된 프로모션 대상 상품 중 적어도 같은 그룹 상품 하나는 수령해야 합니다.%n", product.getName());
                return false;
            }
        }
        return true;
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
