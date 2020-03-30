package de.ovgu.cse.montecarlosimulator.res.optimizer;

import org.apfloat.Apfloat;

import java.math.BigDecimal;
import java.util.List;

public interface IOptimizer {

    Apfloat optimize(Apfloat[] _pNew, int _maxItCnt);
}
