package be.kdg.sa.backend.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;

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
}
