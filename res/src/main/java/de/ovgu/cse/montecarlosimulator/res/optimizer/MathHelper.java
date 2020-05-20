package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;

public class MathHelper {

    public static BigDecimal sign(BigDecimal a, BigDecimal b){
        if( b.compareTo(BigDecimal.ZERO) > 1){
            if (a.compareTo(BigDecimal.ZERO) > 1){
                return a;
            }else{
                return a.negate();
            }
        }else{
            if (a.compareTo(BigDecimal.ZERO) > 1){
                return a.negate();
            }else{
                return a;
            }
        }
    }
}
