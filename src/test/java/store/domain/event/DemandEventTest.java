package store.domain.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("DemandEvent 도메인 테스트")
class DemandEventTest {

    @Test
    @DisplayName("이벤트는 이름, 날짜, 변화율, 메모를 가진다")
    void createDemandEvent() {
        DemandEvent event = new DemandEvent(
                "손흥민 경기",
                LocalDate.of(2024, 5, 20),
                35,
                "손흥민 경기 있는 날 매출 증가"
        );

        assertThat(event.getName()).isEqualTo("손흥민 경기");
        assertThat(event.getDate()).isEqualTo(LocalDate.of(2024, 5, 20));
        assertThat(event.getChangeRate()).isEqualTo(35);
        assertThat(event.getNote()).isEqualTo("손흥민 경기 있는 날 매출 증가");
    }

    @Test
    @DisplayName("이름/날짜/메모가 비어 있으면 예외가 발생한다")
    void validateFields() {
        assertThatThrownBy(() ->
                new DemandEvent(null, LocalDate.now(), 30, "메모")
        ).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() ->
                new DemandEvent("이벤트", null, 30, "메모")
        ).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() ->
                new DemandEvent("이벤트", LocalDate.now(), 30, "")
        ).isInstanceOf(IllegalArgumentException.class);
    }
}
