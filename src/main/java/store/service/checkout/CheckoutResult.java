package store.service.checkout;

import store.domain.common.Money;

public class CheckoutResult {

    private final Money totalPrice;

    public CheckoutResult(Money totalPrice) {
        validate(totalPrice);
        this.totalPrice = totalPrice;
    }

    private void validate(Money totalPrice) {
        if (totalPrice == null) {
            throw new IllegalArgumentException("[ERROR] 결제 금액은 필수입니다.");
        }
    }

    public Money getTotalPrice() {
        return totalPrice;
    }
}