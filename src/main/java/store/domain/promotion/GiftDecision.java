package store.domain.promotion;

import store.domain.common.Quantity;

public class GiftDecision {

    private final Quantity freeNow;
    private final Quantity kept;

    private GiftDecision(Quantity freeNow, Quantity kept) {
        this.freeNow = freeNow;
        this.kept = kept;
    }

    public static GiftDecision of(Quantity policyFree, Quantity actualFree) {
        validate(policyFree, actualFree);
        Quantity kept = policyFree.minus(actualFree);
        return new GiftDecision(actualFree, kept);
    }

    private static void validate(Quantity policyFree, Quantity actualFree) {
        if (policyFree == null) {
            throw new IllegalArgumentException("[ERROR] 정책상 무료 수량은 필수입니다.");
        }
        if (actualFree == null) {
            throw new IllegalArgumentException("[ERROR] 실제 무료 수량은 필수입니다.");
        }
        if (actualFree.getCount() > policyFree.getCount()) {
            throw new IllegalArgumentException("[ERROR] 실제 지급 수량이 정책상 수량보다 클 수 없습니다.");
        }
    }

    public Quantity getFreeNow() {
        return freeNow;
    }

    public Quantity getKept() {
        return kept;
    }
}