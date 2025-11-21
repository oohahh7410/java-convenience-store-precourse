package store.domain.common;

import java.util.Objects;

public class Quantity {

    private static final int MIN_COUNT = 0;
    private static final String ERROR_MESSAGE = "[ERROR] 수량은 0개 이상이어야 합니다.";

    private final int count;

    public Quantity(int count) {
        validate(count);
        this.count = count;
    }

    private void validate(int count) {
        if (count < MIN_COUNT) {
            throw new IllegalArgumentException(ERROR_MESSAGE);
        }
    }

    public int getCount() {
        return count;
    }

    public Quantity plus(Quantity other) {
        return new Quantity(this.count + other.count);
    }

    public Quantity minus(Quantity other) {
        return new Quantity(this.count - other.count);
    }

    public Quantity multiply(int times) {
        if (times < 0) {
            throw new IllegalArgumentException("[ERROR] 곱하는 수는 음수일 수 없습니다.");
        }
        return new Quantity(this.count * times);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quantity quantity = (Quantity) o;
        return count == quantity.count;
    }

    @Override
    public int hashCode() {
        return Objects.hash(count);
    }
}