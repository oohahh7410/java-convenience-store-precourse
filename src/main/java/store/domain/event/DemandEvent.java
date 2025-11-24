package store.domain.event;

import java.time.LocalDate;
import java.util.Objects;

public class DemandEvent {

    private final String name;
    private final LocalDate date;
    private final LocalDate notifyFromDate;
    private final int changeRate;
    private final String note;

    public DemandEvent(String name,
                       LocalDate date,
                       LocalDate notifyFromDate,
                       int changeRate,
                       String note) {
        validate(name, date, notifyFromDate, note);
        this.name = name.trim();
        this.date = date;
        this.notifyFromDate = notifyFromDate;
        this.changeRate = changeRate;
        this.note = note.trim();
    }

    private void validate(String name,
                          LocalDate date,
                          LocalDate notifyFromDate,
                          String note) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 수요 이벤트 이름은 필수입니다.");
        }
        if (date == null) {
            throw new IllegalArgumentException("[ERROR] 이벤트 날짜는 필수입니다.");
        }
        if (notifyFromDate == null) {
            throw new IllegalArgumentException("[ERROR] 알림 시작일은 필수입니다.");
        }
        if (notifyFromDate.isAfter(date)) {
            throw new IllegalArgumentException("[ERROR] 알림 시작일은 이벤트 날짜 이후일 수 없습니다.");
        }
        if (note == null || note.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 수요 이벤트 메모는 필수입니다.");
        }
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalDate getNotifyFromDate() {
        return notifyFromDate;
    }

    public int getChangeRate() {
        return changeRate;
    }

    public String getNote() {
        return note;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DemandEvent)) return false;
        DemandEvent that = (DemandEvent) o;
        return changeRate == that.changeRate &&
                Objects.equals(name, that.name) &&
                Objects.equals(date, that.date) &&
                Objects.equals(notifyFromDate, that.notifyFromDate) &&
                Objects.equals(note, that.note);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, date, notifyFromDate, changeRate, note);
    }
}

