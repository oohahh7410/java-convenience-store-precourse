package store.domain.event;

import java.time.LocalDate;
import java.util.Objects;

public class DemandEvent {

    private final String name;
    private final LocalDate date;
    private final int changeRate;
    private final String note;

    public DemandEvent(String name, LocalDate date, int changeRate, String note) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 이벤트 이름은 필수입니다.");
        }
        if (date == null) {
            throw new IllegalArgumentException("[ERROR] 이벤트 날짜는 필수입니다.");
        }
        if (note == null || note.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 이벤트 메모는 필수입니다.");
        }
        this.name = name;
        this.date = date;
        this.changeRate = changeRate;
        this.note = note;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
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
                Objects.equals(note, that.note);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, date, changeRate, note);
    }
}
