package store.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.common.Money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("DonationRepository 기부 금액 저장소 테스트")
class DonationRepositoryTest {

    private final DonationRepository repository = new DonationRepository();

    @Test
    @DisplayName("점포 기부액과 전체 기부액을 함께 누적한다")
    void donateForStoreAccumulatesStoreAndChain() {
        repository.donateForStore(new Money(1000));

        assertThat(repository.getStoreDonation()).isEqualTo(new Money(1000));
        assertThat(repository.getTotalChainDonation()).isEqualTo(new Money(1000));
    }

    @Test
    @DisplayName("여러 번 기부하면 점포와 전체 기부액이 모두 누적된다")
    void donateForStoreMultipleTimes() {
        repository.donateForStore(new Money(1000));
        repository.donateForStore(new Money(500));

        assertThat(repository.getStoreDonation()).isEqualTo(new Money(1500));
        assertThat(repository.getTotalChainDonation()).isEqualTo(new Money(1500));
    }

    @Test
    @DisplayName("기존 donate 메서드는 전체 기부액에 누적된다")
    void donateKeepsBackwardCompatibility() {
        repository.donate(new Money(2000));

        assertThat(repository.getTotalDonation()).isEqualTo(new Money(2000));
        assertThat(repository.getTotalChainDonation()).isEqualTo(new Money(2000));
        assertThat(repository.getStoreDonation()).isEqualTo(new Money(2000));
    }

    @Test
    @DisplayName("기부 금액이 null이면 예외가 발생한다")
    void throwExceptionWhenAmountIsNull() {
        assertThatThrownBy(() -> repository.donateForStore(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }
}
