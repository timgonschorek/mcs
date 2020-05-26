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

    public static BigDecimal getDigits(BigDecimal _input){
        _input = _input.stripTrailingZeros();
        _input = _input.remainder(BigDecimal.ONE);
        return _input;
    }

}
