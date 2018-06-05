package de.ovgu.cse.montecarlosimulator.optimizer;

import java.math.BigDecimal;
import java.util.List;

public class Df1dim {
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
    BigDecimal funcd(BigDecimal scalar){
        for(int i=0; i < n; i++){
            xt[i] = p[i].add(scalar.multiply(xi[i]));
        }
        return GoalVarFuncDefinition.funVariance(p, xt, witnessPaths);
    }

    BigDecimal dfuncd(BigDecimal scalar){
        BigDecimal df1 = BigDecimal.ZERO;
        this.dft = GoalVarFuncDefinition.dfunVariance(p, xt, witnessPaths, this.p_distMap);
        for (int i=0; i < n; i++){
            df1 = df1.add(this.dft[i].multiply(this.xi[i]));
        }
        return df1;
    }
}
