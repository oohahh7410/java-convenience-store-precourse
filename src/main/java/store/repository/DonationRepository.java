package store.repository;

import store.domain.common.Money;

public class DonationRepository {

    private Money totalDonation = new Money(0);

    public void donate(Money amount) {
        validate(amount);
        totalDonation = totalDonation.plus(amount);
    }

    public Money getTotalDonation() {
        return totalDonation;
    }

    private void validate(Money amount) {
        if (amount == null) {
            throw new IllegalArgumentException("[ERROR] 기부 금액은 필수입니다.");
        }
    }
}
