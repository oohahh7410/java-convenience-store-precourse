package store.domain.promotion;

import store.domain.common.Quantity;

import java.time.LocalDate;

public class Promotion {

    private final String name;
    private final Quantity buy;
    private final Quantity free; // get -> free로 명확하게 표현 (Good!)
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Promotion(String name, Quantity buy, Quantity free, LocalDate startDate, LocalDate endDate) {
        validate(name, buy, free, startDate, endDate);
        this.name = name;
        this.buy = buy;
        this.free = free;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    private void validate(String name, Quantity buy, Quantity free, LocalDate startDate, LocalDate endDate) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 프로모션 이름은 필수입니다.");
        }
        if (buy == null || buy.getCount() <= 0) {
            throw new IllegalArgumentException("[ERROR] 구매 조건 수량은 1 이상이어야 합니다.");
        }
        if (free == null || free.getCount() <= 0) {
            throw new IllegalArgumentException("[ERROR] 증정 수량은 1 이상이어야 합니다.");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("[ERROR] 프로모션 기간은 필수입니다.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("[ERROR] 종료일은 시작일보다 앞설 수 없습니다.");
        }
    }

    public boolean isActive(LocalDate date) {
        if (date == null) {
            return false;
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public Quantity calculateFreeQuantity(Quantity purchase, Quantity stock) {
        if (purchase == null) {
            throw new IllegalArgumentException("[ERROR] 구매 수량은 필수입니다.");
        }
        if (stock == null) {
            throw new IllegalArgumentException("[ERROR] 재고 수량은 필수입니다.");
        }

        // 1세트 = N개 구매 + M개 증정
        int setSize = buy.getCount() + free.getCount();

        // 구매 수량으로 만들 수 있는 세트 수
        int purchaseSets = purchase.getCount() / setSize;

        // 현재 재고로 만들 수 있는 세트 수
        int stockSets = stock.getCount() / setSize;

        // 둘 중 더 적은 쪽(제약 조건)을 따름
        // 예: 구매는 10세트치 했어도, 재고가 1세트뿐이면 1세트만 적용
        int appliedSets = Math.min(purchaseSets, stockSets);

        return new Quantity(appliedSets * free.getCount());
    }

    public String getName() {
        return name;
    }

    public Quantity getBuyQuantity() {
        return buy;
    }

    public Quantity getFreeQuantity() {
        return free;
    }
}