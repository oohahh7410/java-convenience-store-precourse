package store.domain.promotion;

import store.domain.common.Quantity;

import java.time.LocalDate;
import java.util.Objects;

public class Promotion {

    private final String name;
    private final Quantity buy;
    private final Quantity free;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final PromotionGroupId groupId;

    public Promotion(
            String name,
            Quantity buy,
            Quantity free,
            LocalDate startDate,
            LocalDate endDate,
            PromotionGroupId groupId
    ) {
        validate(name, buy, free, startDate, endDate, groupId);
        this.name = name;
        this.buy = buy;
        this.free = free;
        this.startDate = startDate;
        this.endDate = endDate;
        this.groupId = groupId;
    }

    private void validate(
            String name,
            Quantity buy,
            Quantity free,
            LocalDate startDate,
            LocalDate endDate,
            PromotionGroupId groupId
    ) {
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
        if (groupId == null) {
            throw new IllegalArgumentException("[ERROR] 프로모션 그룹 ID는 필수입니다.");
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

        int setSize = buy.getCount() + free.getCount();

        int purchaseSets = purchase.getCount() / setSize;
        int stockSets = stock.getCount() / setSize;
        int appliedSets = Math.min(purchaseSets, stockSets);

        return new Quantity(appliedSets * free.getCount());
    }

    public Quantity calculateMaxFreeQuantity(Quantity purchase) {
        if (purchase == null) {
            throw new IllegalArgumentException("[ERROR] 구매 수량은 필수입니다.");
        }

        int setSize = buy.getCount() + free.getCount();
        int requestedSets = purchase.getCount() / setSize;

        return new Quantity(requestedSets * free.getCount());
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

    public PromotionGroupId getGroupId() {
        return groupId;
    }

    public boolean isSameGroup(Promotion other) {
        if (other == null) {
            return false;
        }
        return Objects.equals(this.groupId, other.groupId);
    }
}
