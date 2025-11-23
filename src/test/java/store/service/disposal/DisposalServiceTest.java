package store.service.disposal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;
import store.repository.DonationRepository;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DisposalService 폐기 및 기부 서비스 테스트")
class DisposalServiceTest {

    @Test
    @DisplayName("상품 폐기 시 본사 마진의 5%가 기부로 적립된다")
    void donateFivePercentOfHeadQuarterMarginOnDisposal() {
        Product sandwich = new Product("샌드위치", new Money(3_000));
        DonationRepository donationRepository = new DonationRepository();
        DisposalService disposalService = new DisposalService(donationRepository);

        disposalService.dispose(sandwich, new Quantity(2));

        assertThat(donationRepository.getTotalDonation())
                .isEqualTo(new Money(90));
    }

    @Test
    @DisplayName("여러 번 폐기하면 본사 마진의 5% 기부금이 누적된다")
    void donationIsAccumulatedWhenDisposingMultipleTimes() {
        Product sandwich = new Product("샌드위치", new Money(3_000));
        DonationRepository donationRepository = new DonationRepository();
        DisposalService disposalService = new DisposalService(donationRepository);

        disposalService.dispose(sandwich, new Quantity(1));

        disposalService.dispose(sandwich, new Quantity(2));

        assertThat(donationRepository.getTotalDonation())
                .isEqualTo(new Money(135));
    }
}
