package store.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.event.DemandEvent;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DemandEventRepository 테스트")
class DemandEventRepositoryTest {

    @Test
    @DisplayName("이벤트를 저장하고 전체 조회할 수 있다")
    void saveAndFindAll() {
        DemandEventRepository repo = new DemandEventRepository();

        DemandEvent e1 = new DemandEvent("A", LocalDate.of(2024, 5, 1), 10, "메모1");
        DemandEvent e2 = new DemandEvent("B", LocalDate.of(2024, 5, 2), 20, "메모2");

        repo.save(e1);
        repo.save(e2);

        List<DemandEvent> all = repo.findAll();
        assertThat(all).containsExactly(e1, e2);
    }

    @Test
    @DisplayName("특정 날짜의 이벤트만 조회할 수 있다")
    void findByDate() {
        DemandEventRepository repo = new DemandEventRepository();

        DemandEvent e1 = new DemandEvent("A", LocalDate.of(2024, 5, 2), 10, "메모");
        DemandEvent e2 = new DemandEvent("B", LocalDate.of(2024, 5, 3), 20, "메모");
        DemandEvent e3 = new DemandEvent("C", LocalDate.of(2024, 5, 2), -15, "메모");

        repo.save(e1);
        repo.save(e2);
        repo.save(e3);

        List<DemandEvent> events = repo.findByDate(LocalDate.of(2024, 5, 2));

        assertThat(events).containsExactly(e1, e3);
    }
}
