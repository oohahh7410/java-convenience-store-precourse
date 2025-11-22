package store.service.checkout;

import store.domain.cart.Cart;
import store.domain.cart.CartItem;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.inventory.Stock;
import store.domain.product.Product;
import store.domain.promotion.Promotion;
import store.domain.promotion.PromotionCatalog;
import store.service.storage.StorageService;

import java.time.LocalDate;
import java.util.Optional;

public class CheckoutService {

    private final Inventory inventory;
    private final PromotionCatalog promotionCatalog;
    private final StorageService storageService;

    public CheckoutService(Inventory inventory, PromotionCatalog promotionCatalog, StorageService storageService) {
        validate(inventory, promotionCatalog, storageService);
        this.inventory = inventory;
        this.promotionCatalog = promotionCatalog;
        this.storageService = storageService;
    }

    private void validate(Inventory inventory, PromotionCatalog promotionCatalog, StorageService storageService) {
        if (inventory == null) {
            throw new IllegalArgumentException("[ERROR] 재고 정보는 필수입니다.");
        }
        if (promotionCatalog == null) {
            throw new IllegalArgumentException("[ERROR] 프로모션 정보는 필수입니다.");
        }
        if (storageService == null) {
            throw new IllegalArgumentException("[ERROR] 보관 서비스는 필수입니다.");
        }
    }

    public CheckoutResult checkout(Cart cart, LocalDate checkoutDate) {
        validateCheckoutParams(cart, checkoutDate);

        Money totalPrice = new Money(0);

        for (CartItem item : cart.getItems()) {
            Money linePrice = calculateLinePrice(item, checkoutDate);
            totalPrice = totalPrice.plus(linePrice);

            processStockAndStorage(item.getProduct(), item.getQuantity());
        }

        return new CheckoutResult(totalPrice);
    }

    private void validateCheckoutParams(Cart cart, LocalDate checkoutDate) {
        if (cart == null) {
            throw new IllegalArgumentException("[ERROR] 장바구니는 필수입니다.");
        }
        if (checkoutDate == null) {
            throw new IllegalArgumentException("[ERROR] 결제 일자는 필수입니다.");
        }
    }

    private Money calculateLinePrice(CartItem item, LocalDate checkoutDate) {
        Product product = item.getProduct();
        Quantity purchaseQuantity = item.getQuantity();

        Quantity maxFreeQuantity = calculateMaxFreeQuantity(product, purchaseQuantity, checkoutDate);

        int payingCount = purchaseQuantity.getCount() - maxFreeQuantity.getCount();
        return product.getPrice().multiply(payingCount);
    }

    private Quantity calculateMaxFreeQuantity(Product product, Quantity purchaseQuantity, LocalDate checkoutDate) {
        Optional<Promotion> promotionOptional = promotionCatalog.findPromotion(product);

        if (promotionOptional.isEmpty()) {
            return new Quantity(0);
        }

        Promotion promotion = promotionOptional.get();
        if (!promotion.isActive(checkoutDate)) {
            return new Quantity(0);
        }

        return promotion.calculateMaxFreeQuantity(purchaseQuantity);
    }

    private void processStockAndStorage(Product product, Quantity purchaseQuantity) {
        Stock currentStock = inventory.getStock(product);
        int stockCount = currentStock.getQuantity().getCount();
        int purchaseCount = purchaseQuantity.getCount();

        int giveNowCount = Math.min(stockCount, purchaseCount);
        int keepCount = purchaseCount - giveNowCount;

        if (giveNowCount > 0) {
            inventory.deduct(product, new Quantity(giveNowCount));
        }

        if (keepCount > 0) {
            storageService.store(product, new Quantity(keepCount));
        }
    }
}