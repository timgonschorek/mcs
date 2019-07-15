package de.ovgu.cse.montecarlosimulator.optimizer.goalfunc;

import de.ovgu.cse.montecarlosimulator.optimizer.GoalVarFuncDefinition;

import java.math.BigDecimal;
import java.util.List;

public interface Idf1dim {
    BigDecimal funcd(BigDecimal scalar);

    BigDecimal dfuncd(BigDecimal scalar);
}
