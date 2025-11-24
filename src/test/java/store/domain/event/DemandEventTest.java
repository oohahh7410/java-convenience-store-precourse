package store.domain.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("DemandEvent 수요 이벤트 도메인 테스트")
class DemandEventTest {

    @Test
    @DisplayName("이름, 이벤트 날짜, 알림 시작일, 변화율, 메모로 수요 이벤트를 생성한다")
    void createDemandEvent() {
        LocalDate eventDate = LocalDate.of(2024, 11, 25);
        LocalDate notifyFromDate = LocalDate.of(2024, 11, 23);

        DemandEvent event = new DemandEvent(
                "손흥민 경기",
                eventDate,
                notifyFromDate,
                35,
                "손흥민 경기 있는 날 매출이 약 30% 이상 증가했던 날입니다."
        );

        assertThat(event.getName()).isEqualTo("손흥민 경기");
        assertThat(event.getDate()).isEqualTo(eventDate);
        assertThat(event.getNotifyFromDate()).isEqualTo(notifyFromDate);
        assertThat(event.getChangeRate()).isEqualTo(35);
        assertThat(event.getNote()).isEqualTo("손흥민 경기 있는 날 매출이 약 30% 이상 증가했던 날입니다.");
    }

    @Test
    @DisplayName("알림 시작일이 이벤트 날짜 이후이면 예외가 발생한다")
    void throwExceptionWhenNotifyFromDateAfterEventDate() {
        LocalDate eventDate = LocalDate.of(2024, 11, 25);
        LocalDate notifyFromDate = LocalDate.of(2024, 11, 26);

        assertThatThrownBy(() -> new DemandEvent(
                "손흥민 경기",
                eventDate,
                notifyFromDate,
                35,
                "메모"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("이름이 비어 있으면 예외가 발생한다")
    void throwExceptionWhenNameBlank() {
        LocalDate eventDate = LocalDate.of(2024, 11, 25);
        LocalDate notifyFromDate = LocalDate.of(2024, 11, 23);

        assertThatThrownBy(() -> new DemandEvent(
                " ",
                eventDate,
                notifyFromDate,
                35,
                "메모"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }

    @Test
    @DisplayName("이벤트 날짜 또는 알림 시작일이 null이면 예외가 발생한다")
    void throwExceptionWhenDateNull() {
        LocalDate eventDate = LocalDate.of(2024, 11, 25);
        LocalDate notifyFromDate = LocalDate.of(2024, 11, 23);

        assertThatThrownBy(() -> new DemandEvent(
                "손흥민 경기",
                null,
                notifyFromDate,
                35,
                "메모"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");

        assertThatThrownBy(() -> new DemandEvent(
                "손흥민 경기",
                eventDate,
                null,
                35,
                "메모"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR]");
    }
}
