package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;


public class ZeroVarianceApproach {

    public BigDecimal[] ProbailitiyQ;

    public ZeroVarianceApproach(){
        this.ProbailitiyQ = addProbability();
    }

    public static BigDecimal[] addProbability(){
        BigDecimal[] probabiliyQArray = {BigDecimal.valueOf(0.0009970069),BigDecimal.valueOf(0.000998004),BigDecimal.valueOf(0.998002992),BigDecimal.valueOf(0.000009981),BigDecimal.valueOf(0.000009981),
                BigDecimal.valueOf(0.0000000998104799),BigDecimal.valueOf(0.0000000998104799),BigDecimal.valueOf(0.0000997007),BigDecimal.valueOf(0.0000997007),BigDecimal.valueOf(0.000098004),BigDecimal.valueOf(0.000098004),
                BigDecimal.valueOf(0.0000000998104799),BigDecimal.valueOf(0.000098004),BigDecimal.valueOf(0.0009970069),BigDecimal.valueOf(0.0000997007),BigDecimal.valueOf(0.000000000998104799),BigDecimal.valueOf(0.000000997005885),
                BigDecimal.valueOf(0.000000997005885),BigDecimal.valueOf(0.000000000000998104799),BigDecimal.valueOf(0.000000998094818),BigDecimal.valueOf(0.000009981),BigDecimal.valueOf(0.9980948176)};

        return probabiliyQArray;
    }

}
