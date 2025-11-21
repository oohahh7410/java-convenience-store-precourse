package store.domain.common;

import java.util.Objects;

public class Money {

    private static final int MIN_AMOUNT = 0;
    private static final String ERROR_MESSAGE = "[ERROR] 금액은 0원 이상이어야 합니다.";

    private final int amount;

    public Money(int amount) {
        validate(amount);
        this.amount = amount;
    }

    private void validate(int amount) {
        if (amount < MIN_AMOUNT) {
            throw new IllegalArgumentException(ERROR_MESSAGE);
        }
    }

    public Money plus(Money other) {
        return new Money(this.amount + other.amount);
    }

    public Money minus(Money other) {
        return new Money(this.amount - other.amount);
    }

    public Money multiply(int times) {
        if (times < 0) {
            throw new IllegalArgumentException("[ERROR] 곱하는 수는 음수일 수 없습니다.");
        }
        return new Money(this.amount * times);
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return amount == money.amount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount);
    }
}