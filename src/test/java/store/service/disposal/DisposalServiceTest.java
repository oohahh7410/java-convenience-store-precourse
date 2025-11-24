package store.service.disposal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.inventory.Stock;
import store.domain.product.Product;
import store.repository.DisposalRepository;
import store.repository.DonationRepository;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DisposalService 폐기 및 기부 서비스 테스트")
class DisposalServiceTest {

    @Test
    @DisplayName("상품 폐기 시 재고를 차감하고 본사 마진의 5%가 점포 및 전체 기부로 적립된다")
    void disposeDeductsStockAndDonateFivePercentOfHeadQuarterMargin() {
        Product sandwich = new Product("샌드위치", new Money(3000));
        Inventory inventory = new Inventory(
                Map.of(sandwich, new Stock(new Quantity(10)))
        );
        DonationRepository donationRepository = new DonationRepository();
        DisposalRepository disposalRepository = new DisposalRepository();
        DisposalService disposalService = new DisposalService(inventory, donationRepository, disposalRepository);

        disposalService.dispose(sandwich, new Quantity(2));

        assertThat(inventory.getStock(sandwich).getQuantity())
                .isEqualTo(new Quantity(8));

        assertThat(donationRepository.getStoreDonation())
                .isEqualTo(new Money(90));
        assertThat(donationRepository.getTotalChainDonation())
                .isEqualTo(new Money(90));

        assertThat(disposalRepository.findAll())
                .containsEntry("샌드위치", new Quantity(2));
    }

    @Test
    @DisplayName("여러 번 폐기하면 본사 마진의 5% 기부금이 누적된다")
    void donationIsAccumulatedWhenDisposingMultipleTimes() {
        Product sandwich = new Product("샌드위치", new Money(3000));
        Inventory inventory = new Inventory(
                Map.of(sandwich, new Stock(new Quantity(10)))
        );
        DonationRepository donationRepository = new DonationRepository();
        DisposalRepository disposalRepository = new DisposalRepository();
        DisposalService disposalService = new DisposalService(inventory, donationRepository, disposalRepository);

        disposalService.dispose(sandwich, new Quantity(1));
        disposalService.dispose(sandwich, new Quantity(2));

        assertThat(donationRepository.getStoreDonation())
                .isEqualTo(new Money(135));
        assertThat(donationRepository.getTotalChainDonation())
                .isEqualTo(new Money(135));
    }

    @Test
    @DisplayName("상품을 폐기하면 재고 수량도 함께 차감된다")
    void disposeAlsoDeductsInventoryStock() {
        Product sandwich = new Product("샌드위치", new Money(3000));
        Inventory inventory = new Inventory(
                Map.of(sandwich, new Stock(new Quantity(5)))
        );
        DonationRepository donationRepository = new DonationRepository();
        DisposalRepository disposalRepository = new DisposalRepository();
        DisposalService disposalService = new DisposalService(inventory, donationRepository, disposalRepository);

        disposalService.dispose(sandwich, new Quantity(2));

        assertThat(inventory.getStock(sandwich).getQuantity())
                .isEqualTo(new Quantity(3));
    }
}
