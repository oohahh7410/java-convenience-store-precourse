package store.service.disposal;

import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.product.Product;
import store.repository.DisposalRepository;
import store.repository.DonationRepository;

public class DisposalService {

    private static final int HEAD_QUARTER_MARGIN_RATE = 30;
    private static final int DONATION_RATE = 5;

    private final Inventory inventory;
    private final DonationRepository donationRepository;
    private final DisposalRepository disposalRepository;

    public DisposalService(Inventory inventory,
                           DonationRepository donationRepository,
                           DisposalRepository disposalRepository) {
        if (inventory == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 대상 재고 정보는 필수입니다.");
        }
        if (donationRepository == null) {
            throw new IllegalArgumentException("[ERROR] 기부 저장소는 필수입니다.");
        }
        if (disposalRepository == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 저장소는 필수입니다.");
        }
        this.inventory = inventory;
        this.donationRepository = donationRepository;
        this.disposalRepository = disposalRepository;
    }

    public void dispose(Product product, Quantity quantity) {
        validate(product, quantity);

        inventory.deduct(product, quantity);
        disposalRepository.save(product.getName(), quantity);

        int disposalAmount = product.getPrice().getAmount() * quantity.getCount();
        int headQuarterMargin = disposalAmount * HEAD_QUARTER_MARGIN_RATE / 100;
        int donationAmount = headQuarterMargin * DONATION_RATE / 100;

        donationRepository.donateForStore(new Money(donationAmount));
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
