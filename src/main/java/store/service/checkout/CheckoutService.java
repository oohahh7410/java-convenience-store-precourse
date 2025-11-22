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

import java.time.LocalDate;
import java.util.Optional;

public class CheckoutService {

    private final Inventory inventory;
    private final PromotionCatalog promotionCatalog;

    public CheckoutService(Inventory inventory, PromotionCatalog promotionCatalog) {
        validate(inventory, promotionCatalog);
        this.inventory = inventory;
        this.promotionCatalog = promotionCatalog;
    }

    private void validate(Inventory inventory, PromotionCatalog promotionCatalog) {
        if (inventory == null) {
            throw new IllegalArgumentException("[ERROR] 재고 정보는 필수입니다.");
        }
        if (promotionCatalog == null) {
            throw new IllegalArgumentException("[ERROR] 프로모션 정보는 필수입니다.");
        }
    }

    public CheckoutResult checkout(Cart cart, LocalDate checkoutDate) {
        if (cart == null) {
            throw new IllegalArgumentException("[ERROR] 장바구니는 null일 수 없습니다.");
        }
        if (checkoutDate == null) {
            throw new IllegalArgumentException("[ERROR] 결제 일자는 null일 수 없습니다.");
        }

        Money totalPrice = new Money(0);

        for (CartItem item : cart.getItems()) {
            Money linePrice = calculateLinePrice(item, checkoutDate);
            totalPrice = totalPrice.plus(linePrice);

            inventory.deduct(item.getProduct(), item.getQuantity());
        }

        return new CheckoutResult(totalPrice);
    }

    private Money calculateLinePrice(CartItem item, LocalDate checkoutDate) {
        Product product = item.getProduct();
        Quantity purchaseQuantity = item.getQuantity();

        Quantity freeQuantity = calculateFreeQuantity(product, purchaseQuantity, checkoutDate);

        int purchaseCount = purchaseQuantity.getCount();
        int freeCount = freeQuantity.getCount();
        int payingCount = purchaseCount - freeCount;

        return product.getPrice().multiply(payingCount);
    }

    private Quantity calculateFreeQuantity(Product product, Quantity purchaseQuantity, LocalDate checkoutDate) {
        Optional<Promotion> promotionOptional = promotionCatalog.findPromotion(product);

        if (promotionOptional.isEmpty()) {
            return new Quantity(0);
        }

        Promotion promotion = promotionOptional.get();
        if (!promotion.isActive(checkoutDate)) {
            return new Quantity(0);
        }

        Stock stock = inventory.getStock(product);
        return promotion.calculateFreeQuantity(purchaseQuantity, stock.getQuantity());
    }
}
