package store.domain.promotion;

import java.util.Objects;

public final class PromotionGroupId {

    private final String id;

    public PromotionGroupId(String rawId) {
        String normalized = normalize(rawId);
        validate(normalized);
        this.id = normalized;
    }

    private String normalize(String id) {
        if (id == null) {
            return null;
        }
        return id.trim();
    }

    private void validate(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("[ERROR] 프로모션 그룹 ID는 필수입니다.");
        }
    }

    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PromotionGroupId)) {
            return false;
        }
        PromotionGroupId that = (PromotionGroupId) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
