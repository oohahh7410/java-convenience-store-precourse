package store.service.disposal;

import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;
import store.repository.DonationRepository;

public class DisposalService {

    private static final int HEAD_QUARTER_MARGIN_RATE = 30;
    private static final int DONATION_RATE = 5;

    private final DonationRepository donationRepository;

    public DisposalService(DonationRepository donationRepository) {
        this.donationRepository = donationRepository;
    }

    public void dispose(Product product, Quantity quantity) {
        validate(product, quantity);

        int disposalAmount = product.getPrice().getAmount() * quantity.getCount();
        int headQuarterMargin = disposalAmount * HEAD_QUARTER_MARGIN_RATE / 100;
        int donationAmount = headQuarterMargin * DONATION_RATE / 100;

        donationRepository.donate(new Money(donationAmount));
    }

    private void validate(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 상품은 필수입니다.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 수량은 필수입니다.");
        }
    }
}
