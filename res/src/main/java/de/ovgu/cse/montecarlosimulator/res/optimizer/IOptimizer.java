package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;
import java.util.List;

public interface IOptimizer {

    BigDecimal optimize(List<BigDecimal> _pNew, int _maxItCnt);
}
