package de.ovgu.cse.montecarlosimulator.optimizer.goalfunc;

import de.ovgu.cse.montecarlosimulator.optimizer.GoalVarFuncDefinition;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class Df1dim implements Idf1dim{
    BigDecimal[] p, xi, xt, dft;
    int[] p_distMap;
    int n;
    List<int[]> witnessPaths;

    public Df1dim(BigDecimal[] pp, BigDecimal[] xii, List<int[]> witnessPaths, int[] distMap){
        this.p = pp;
        this.xi = xii;
        n = pp.length;
        xt = new BigDecimal[n];
        dft = new BigDecimal[n];
        this.witnessPaths = witnessPaths;
        this.p_distMap = distMap;
    }

    //TODO: hier müsste die Anpassung für sum pt = 1 irgendwo rein
    public BigDecimal funcd(BigDecimal scalar){
        for(int i=0; i < n; i++){
//            System.out.println("p[" + i + "] = " + p[i] + " --- x[" + i + "] = " + xi[i]);
            BigDecimal xtTemp =  p[i].add(scalar.multiply(xi[i]));
//            System.out.print("xt[" + i + "] = " + xt[i] + " --- ");
            if (xtTemp.compareTo(BigDecimal.ZERO) < 0 ){
               xt[i] = xtTemp.subtract(new BigDecimal(xtTemp.intValue()));
//                xt[i] = new BigDecimal("0.000000001");
                if(xt[i].compareTo(BigDecimal.ZERO) == 0){
                    xt[i]=new BigDecimal("1e-9");
                }
            }
            else if (xtTemp.compareTo(BigDecimal.ONE) > 0 ){
                xt[i] = BigDecimal.ONE.subtract(xtTemp.subtract(new BigDecimal(xtTemp.intValue())));
//                xt[i] = new BigDecimal("0.999999999");
                if(xt[i].compareTo(BigDecimal.ONE) == 0){
                    xt[i]=new BigDecimal("0.999999999");
                }
            }else{
                xt[i] = xtTemp;
            }
            if(xt[i].compareTo(BigDecimal.ZERO) == 0){
                System.out.println("Zero in Df1Dim");
            }
        }
 //       System.out.println("scalar: " + scalar.setScale(9, RoundingMode.HALF_DOWN) + "\n");// + " --- p[" + i + "] = " + p[i] + " --- x[" + i + "] = " + xi[i] + " --- xt[" + i + "] = " + xt[i]);
        return GoalVarFuncDefinition.funVariance(p, xt, witnessPaths);
    }


    public BigDecimal funcd(BigDecimal scalar, BigDecimal[] pNew, BigDecimal[] xiNew){
        for(int i=0; i < n; i++){
            System.out.println("p[" + i + "] = " + pNew[i] + " --- x[" + i + "] = " + xiNew[i]);
            xt[i] = pNew[i].add(scalar.multiply(xiNew[i]));
        }
        return GoalVarFuncDefinition.funVariance(p, xt, witnessPaths);
    }

    public BigDecimal dfuncd(BigDecimal scalar){
        BigDecimal df1 = BigDecimal.ZERO;
        this.dft = GoalVarFuncDefinition.dfunVariance(p, xt, witnessPaths, this.p_distMap);
        for (int i=0; i < n; i++){
            df1 = df1.add(this.dft[i].multiply(this.xi[i]));
        }
        return df1;
    }
}