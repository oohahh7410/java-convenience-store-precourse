package store.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import store.domain.event.DemandEvent;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DemandEventRepository 수요 이벤트 저장소 테스트")
class DemandEventRepositoryTest {

    @Test
    @DisplayName("수요 이벤트를 저장하고 전체 조회할 수 있다")
    void saveAndFindAll() {
        DemandEventRepository repository = new DemandEventRepository();

        DemandEvent event1 = new DemandEvent(
                "손흥민 경기",
                LocalDate.of(2024, 11, 25),
                LocalDate.of(2024, 11, 23),
                35,
                "손흥민 경기 있는 날 매출이 증가"
        );
        DemandEvent event2 = new DemandEvent(
                "프로모션 종료",
                LocalDate.of(2024, 12, 1),
                LocalDate.of(2024, 11, 29),
                -20,
                "행사 종료로 매출 감소"
        );

        repository.save(event1);
        repository.save(event2);

        List<DemandEvent> all = repository.findAll();

        assertThat(all).containsExactly(event1, event2);
    }

    @Test
    @DisplayName("특정 날짜에 발생하는 수요 이벤트만 조회한다")
    void findByDate() {
        DemandEventRepository repository = new DemandEventRepository();

        LocalDate targetDate = LocalDate.of(2024, 11, 25);

        DemandEvent event1 = new DemandEvent(
                "손흥민 경기",
                targetDate,
                LocalDate.of(2024, 11, 23),
                35,
                "손흥민 경기 있는 날 매출이 증가"
        );
        DemandEvent event2 = new DemandEvent(
                "다른 날 이벤트",
                LocalDate.of(2024, 11, 26),
                LocalDate.of(2024, 11, 24),
                10,
                "다른 날"
        );

        repository.save(event1);
        repository.save(event2);

        List<DemandEvent> result = repository.findByDate(targetDate);

        assertThat(result).containsExactly(event1);
    }

    @Test
    @DisplayName("오늘 날짜 기준 활성 수요 이벤트만 조회한다")
    void findActiveOn() {
        DemandEventRepository repository = new DemandEventRepository();

        LocalDate today = LocalDate.of(2024, 11, 23);

        DemandEvent active = new DemandEvent(
                "손흥민 경기",
                LocalDate.of(2024, 11, 25),
                LocalDate.of(2024, 11, 23),
                35,
                "손흥민 경기 있는 날 매출이 증가"
        );
        DemandEvent notStartedYet = new DemandEvent(
                "너무 이른 알림",
                LocalDate.of(2024, 11, 25),
                LocalDate.of(2024, 11, 24),
                10,
                "아직 알림 시작 전"
        );
        DemandEvent alreadyFinished = new DemandEvent(
                "지난주 행사",
                LocalDate.of(2024, 11, 20),
                LocalDate.of(2024, 11, 18),
                15,
                "지난 이벤트"
        );

        repository.save(active);
        repository.save(notStartedYet);
        repository.save(alreadyFinished);

        List<DemandEvent> result = repository.findActiveOn(today);

        assertThat(result).containsExactly(active);
    }
}
