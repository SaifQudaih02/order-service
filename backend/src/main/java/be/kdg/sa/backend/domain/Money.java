package be.kdg.sa.backend.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.util.Objects;

@ValueObject
public record Money(BigDecimal amount) {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public static Money of(final int amount) {
        return new Money(BigDecimal.valueOf(amount));
    }

    public Money add(final Money money) {
        return new Money(this.amount.add(money.amount));
    }

    public Money multiply(final int amount) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(amount)));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        // Use compareTo instead of equals to ignore scale differences
        return amount.compareTo(money.amount) == 0;
    }

    @Override
    public int hashCode() {
        // Use stripTrailingZeros for consistent hashing
        return Objects.hash(amount.stripTrailingZeros());
    }
}
