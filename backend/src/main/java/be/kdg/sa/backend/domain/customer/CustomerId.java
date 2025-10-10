package be.kdg.sa.backend.domain.customer;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record CustomerId(UUID customerId) {
    public CustomerId{
        Assert.notNull(customerId , "id can not be null");
    }
}
