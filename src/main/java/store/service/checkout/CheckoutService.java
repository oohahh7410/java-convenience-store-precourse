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
import store.domain.promotion.PromotionGroupId;
import store.service.storage.StorageService;

import java.time.LocalDate;
import java.util.*;

public class CheckoutService {

    private final Inventory inventory;
    private final PromotionCatalog promotionCatalog;
    private final StorageService storageService;

    public CheckoutService(Inventory inventory, PromotionCatalog promotionCatalog, StorageService storageService) {
        this.inventory = inventory;
        this.promotionCatalog = promotionCatalog;
        this.storageService = storageService;
    }

    public CheckoutResult checkout(Cart cart, LocalDate checkoutDate) {
        return checkout(cart, checkoutDate, true, Collections.emptyMap());
    }

    public CheckoutResult checkout(Cart cart, LocalDate checkoutDate, boolean useStorage) {
        return checkout(cart, checkoutDate, useStorage, Collections.emptyMap());
    }

    public CheckoutResult checkout(
            Cart cart,
            LocalDate checkoutDate,
            boolean useStorage,
            Map<Product, Quantity> receiveQuantities
    ) {
        processStockAndStorage(cart, useStorage, receiveQuantities);

        Map<Product, Integer> freeCounts = new HashMap<>();
        Money totalPrice = calculateTotalPrice(cart, checkoutDate, freeCounts);

        return new CheckoutResult(totalPrice, storageService.getStoredItems(), freeCounts);
    }

    private void processStockAndStorage(
            Cart cart,
            boolean useStorage,
            Map<Product, Quantity> receiveQuantities
    ) {
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            int purchaseCount = item.getQuantity().getCount();

            int pickup = receiveQuantities
                    .getOrDefault(product, new Quantity(purchaseCount))
                    .getCount();

            Stock stock = inventory.getStock(product);
            int stockCount = stock.getQuantity().getCount();

            int giveNow = Math.min(stockCount, pickup);
            int storeCount = purchaseCount - giveNow;

            if (giveNow > 0) {
                inventory.deduct(product, new Quantity(giveNow));
            }

            if (storeCount > 0 && useStorage) {
                storageService.store(product, new Quantity(storeCount));
            }
        }
    }

    private Money calculateTotalPrice(Cart cart, LocalDate checkoutDate, Map<Product, Integer> freeCounts) {
        Map<PromotionGroupId, List<CartItem>> groupedItems = groupCartItems(cart, checkoutDate);
        List<CartItem> remainingItems = getRemainingItems(cart, groupedItems);

        Money groupTotal = calculateGroupTotal(groupedItems, freeCounts);
        
        Money remainingTotal = calculateRemainingTotal(remainingItems);

        return groupTotal.plus(remainingTotal);
    }

    private Map<PromotionGroupId, List<CartItem>> groupCartItems(Cart cart, LocalDate checkoutDate) {
        Map<PromotionGroupId, List<CartItem>> groups = new HashMap<>();

        for (CartItem item : cart.getItems()) {
            Optional<Promotion> promotion = promotionCatalog.findPromotion(item.getProduct());
            if (promotion.isPresent() && promotion.get().isActive(checkoutDate)) {
                PromotionGroupId groupId = promotion.get().getGroupId();
                groups.computeIfAbsent(groupId, k -> new ArrayList<>()).add(item);
            }
        }
        return groups;
    }

    private List<CartItem> getRemainingItems(Cart cart, Map<PromotionGroupId, List<CartItem>> groupedItems) {
        List<CartItem> allGrouped = groupedItems.values().stream()
                .flatMap(List::stream)
                .toList();

        List<CartItem> remaining = new ArrayList<>(cart.getItems());
        remaining.removeAll(allGrouped);
        return remaining;
    }

    private Money calculateGroupTotal(Map<PromotionGroupId, List<CartItem>> groupedItems,
                                      Map<Product, Integer> freeCounts) {
        Money total = new Money(0);
        for (List<CartItem> items : groupedItems.values()) {
            total = total.plus(calculateSingleGroupPrice(items, freeCounts));
        }
        return total;
    }


    private Money calculateSingleGroupPrice(List<CartItem> items,
                                            Map<Product, Integer> freeCounts) {
        List<Product> products = flattenProducts(items);
        products.sort(Comparator.comparing(p -> p.getPrice().getAmount()));

        Promotion promotion = promotionCatalog.findPromotion(items.get(0).getProduct()).orElseThrow();

        Quantity totalQuantity = new Quantity(products.size());
        int freeCount = promotion.calculateMaxFreeQuantity(totalQuantity).getCount();

        Money price = new Money(0);
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            if (i < freeCount) {

                freeCounts.merge(product, 1, Integer::sum);
            } else {
                price = price.plus(product.getPrice());
            }
        }
        return price;
    }

    private List<Product> flattenProducts(List<CartItem> items) {
        List<Product> products = new ArrayList<>();
        for (CartItem item : items) {
            for (int i = 0; i < item.getQuantity().getCount(); i++) {
                products.add(item.getProduct());
            }
        }
        return products;
    }

    private Money calculateRemainingTotal(List<CartItem> items) {
        Money total = new Money(0);
        for (CartItem item : items) {
            Money itemPrice = item.getProduct().getPrice().multiply(item.getQuantity().getCount());
            total = total.plus(itemPrice);
        }
        return total;
    }
}

