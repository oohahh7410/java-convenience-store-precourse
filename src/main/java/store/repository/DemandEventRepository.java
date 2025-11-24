package store.repository;

import store.domain.event.DemandEvent;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class DemandEventRepository {

    private final List<DemandEvent> events = new ArrayList<>();

    public void save(DemandEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("[ERROR] 이벤트는 null일 수 없습니다.");
        }
        events.add(event);
    }

    public List<DemandEvent> findAll() {
        return Collections.unmodifiableList(events);
    }

    public List<DemandEvent> findByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("[ERROR] 날짜는 null일 수 없습니다.");
        }
        return events.stream()
                .filter(e -> e.getDate().equals(date))
                .collect(Collectors.toList());
    }
}
