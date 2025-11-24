package store.repository;

import store.domain.common.Money;

public class DonationRepository {

    private Money totalChainDonation = new Money(0);
    private Money storeDonation = new Money(0);

    public void donateForStore(Money amount) {
        validate(amount);
        storeDonation = storeDonation.plus(amount);
        totalChainDonation = totalChainDonation.plus(amount);
    }

    public Money getTotalChainDonation() {
        return totalChainDonation;
    }

    public Money getStoreDonation() {
        return storeDonation;
    }

    public void donate(Money amount) {
        donateForStore(amount);
    }

    public Money getTotalDonation() {
        return totalChainDonation;
    }

    private void validate(Money amount) {
        if (amount == null) {
            throw new IllegalArgumentException("[ERROR] 기부 금액은 필수입니다.");
        }
    }
}