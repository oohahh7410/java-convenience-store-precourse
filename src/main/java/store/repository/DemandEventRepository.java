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
            throw new IllegalArgumentException("[ERROR] 저장할 수요 이벤트는 필수입니다.");
        }
        events.add(event);
    }

    public List<DemandEvent> findAll() {
        return Collections.unmodifiableList(events);
    }

    public List<DemandEvent> findByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("[ERROR] 조회할 날짜는 필수입니다.");
        }
        return events.stream()
                .filter(event -> event.getDate().equals(date))
                .collect(Collectors.toList());
    }

    public List<DemandEvent> findActiveOn(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("[ERROR] 조회할 날짜는 필수입니다.");
        }
        return events.stream()
                .filter(event ->
                        (event.getNotifyFromDate().isBefore(today) || event.getNotifyFromDate().isEqual(today)) &&
                                (event.getDate().isAfter(today) || event.getDate().isEqual(today))
                )
                .collect(Collectors.toList());
    }
}
