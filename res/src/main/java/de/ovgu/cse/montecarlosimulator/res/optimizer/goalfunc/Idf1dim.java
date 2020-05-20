package de.ovgu.cse.montecarlosimulator.res.optimizer.goalfunc;

import java.math.BigDecimal;

public interface Idf1dim {
    BigDecimal funcd(BigDecimal scalar);

    BigDecimal dfuncd(BigDecimal scalar);
}
