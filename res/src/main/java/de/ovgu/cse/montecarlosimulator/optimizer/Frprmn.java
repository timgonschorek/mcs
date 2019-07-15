package de.ovgu.cse.montecarlosimulator.optimizer;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

public class Frprmn extends Dlinemethod{

    int iter;
    BigDecimal fret;
    BigDecimal ftol = new BigDecimal("1e-64");

    public Frprmn(){
        this.m_probWeight = BigDecimal.ZERO;
    }



    public Frprmn(BigDecimal _probWeight, final BigDecimal[] _relPathWeigth) {
        this.m_probWeight = _probWeight;
        this.m_relPathProbWeight = _relPathWeigth;
    }
    public BigDecimal[] minimize(BigDecimal[] pp, List<int[]> witnessPaths, int[] p_distMap){
//        double annealingTemp = m_probWeight.doubleValue() / Math.log((double)1/(double)0.9);
        double annealingTemp = m_probWeight.doubleValue() * 0.1;
        int ITMAX = 100;
        this.p_distMap = p_distMap;
        BigDecimal EPS = new BigDecimal("1e-64");
        BigDecimal GTOL = new BigDecimal("1e-32");
        BigDecimal gg, dgg;
        int n = pp.length;
//        p = pp.clone();
        p = initVector(p_distMap);


        BigDecimal[] g = new BigDecimal[n];
        BigDecimal[] h = new BigDecimal[n];

        xi = new BigDecimal[n];
        BigDecimal fp = GoalVarFuncDefinition.funVariance(pp, p, witnessPaths, this.m_relPathProbWeight);
        xi = GoalVarFuncDefinition.dfunVariance(pp, p, witnessPaths, p_distMap, this.m_relPathProbWeight);

        for(int i=0; i < n; i++){
            g[i] = xi[i].negate();
            xi[i] = h[i] = g[i];
        }

        SimulatedAnealing simAn = new SimulatedAnealing(this.m_probWeight, new BigDecimal("10e-9"), pp, p_distMap, witnessPaths, this.m_relPathProbWeight,1 );

        for(int its=0; its<ITMAX; its++){
            iter = its;

            //execute the line minimization on xi
            fret = linmin(pp, witnessPaths);
            fret = simAn.optimize(p,100);

            // 2*(neuer Wert - alter Wert) <= e-8 * ( neuer Wert + alter Wert + EPS
            if(new BigDecimal(2).multiply(fret.subtract(fp).abs()).compareTo(ftol.multiply(fret.abs().add(fp.abs()).add(EPS))) < 1){
                return p;
            }
            fp=fret;
            xi = GoalVarFuncDefinition.dfunVariance(pp, p, witnessPaths, p_distMap, this.m_relPathProbWeight);

            BigDecimal test = BigDecimal.ZERO;
            BigDecimal den = fp.max(BigDecimal.ONE);

            for(int i=0; i < n; i++) {
                BigDecimal temp = xi[i].abs().multiply(p[i].abs().max(BigDecimal.ONE)).divide(den,MathContext.DECIMAL128);
                if (temp.compareTo(test) > 0) {
                    test = temp;
                }
            }
            if(test.compareTo(GTOL) < 0){
                return p;
            }

            // searching in the neighborhood

            // ==> update xi
            dgg =gg = BigDecimal.ZERO;
            for (int i=0; i < n; i++){
                gg = gg.add(g[i].multiply(g[i]));
                dgg = dgg.add(xi[i].add(g[i])).multiply(xi[i]);
            }
            if(gg.compareTo(BigDecimal.ZERO) == 0){
                return p;
            }
            BigDecimal gam = dgg.divide(gg, MathContext.DECIMAL128);

            for(int i=0; i <n;i++){
                g[i] = xi[i].negate();
                xi[i] = h[i] = g[i].add(gam.multiply(h[i]));
            }
            // <== update xi

            //update temperature
        }
        System.out.println("Too many iterations! Death!!!");
        return p;
    }
    private BigDecimal[] initVector(int[] _distMap){
        BigDecimal[] p = new BigDecimal[_distMap.length];
        int distId = 1;
        int ptr_distStart  = 0;
        for(int i=0; i <= p.length; i++){
            if(i == _distMap.length || _distMap[i] != distId){
                BigDecimal normVal = BigDecimal.ONE.divide(new BigDecimal( i - ptr_distStart),MathContext.DECIMAL128); //mean value of derivatives
                for(; ptr_distStart < i; ptr_distStart++){
                    p[ptr_distStart] = normVal.add(BigDecimal.ZERO);
                }
                if (i<p_distMap.length)
                    distId = p_distMap[i];
            }
        }
//        int i = _distMap.length;
//        BigDecimal normVal = distDValue.divide(new BigDecimal( i - ptr_distStart)); //mean value of derivatives
//        for(; ptr_distStart < i; ptr_distStart++){
//            derivatives[ptr_distStart] = derivatives[ptr_distStart].subtract(normVal);
//        }
        return p;
    }
}
