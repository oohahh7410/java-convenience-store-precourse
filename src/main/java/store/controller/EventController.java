package store.controller;

import store.domain.event.DemandEvent;
import store.repository.DemandEventRepository;
import store.view.InputView;
import store.view.OutputView;

import java.time.LocalDate;
import java.util.List;

public class EventController {

    private final DemandEventRepository repository;
    private final InputView inputView;
    private final OutputView outputView;

    public EventController(DemandEventRepository repository,
                           InputView inputView,
                           OutputView outputView) {
        if (repository == null) {
            throw new IllegalArgumentException("[ERROR] 수요 이벤트 저장소는 필수입니다.");
        }
        if (inputView == null || outputView == null) {
            throw new IllegalArgumentException("[ERROR] 입출력 뷰는 필수입니다.");
        }
        this.repository = repository;
        this.inputView = inputView;
        this.outputView = outputView;
    }

    public void run() {
        List<DemandEvent> all = repository.findAll();
        outputView.printDemandAlerts(all);

        while (true) {
            boolean register = inputView.readYesNo("새로운 수요 이벤트를 등록하시겠습니까?");
            if (!register) {
                break;
            }

            String name = inputView.readDemandEventName();
            LocalDate date = inputView.readDemandEventDate();
            int changeRate = inputView.readDemandEventChangeRate();
            String note = inputView.readDemandEventNote();
            int daysBefore = inputView.readDemandEventNotifyDaysBefore();

            LocalDate notifyFromDate = date.minusDays(daysBefore);

            DemandEvent event = new DemandEvent(
                    name,
                    date,
                    notifyFromDate,
                    changeRate,
                    note
            );
            repository.save(event);

            outputView.printEventRegistered(event);
        }
    }
}

