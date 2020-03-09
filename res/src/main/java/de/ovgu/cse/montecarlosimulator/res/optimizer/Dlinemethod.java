package de.ovgu.cse.montecarlosimulator.res.optimizer;

import de.ovgu.cse.montecarlosimulator.res.optimizer.goalfunc.Df1dim;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;

public class Dlinemethod {
    protected List<BigDecimal> p = new ArrayList<>();
    protected BigDecimal[] xi = new BigDecimal[1];
    int n;
    BigDecimal bMin = new BigDecimal(1e-9);
    BigDecimal bMax = BigDecimal.ONE.subtract(bMin);
    BigDecimal m_probWeight;
    BigDecimal[] m_relPathProbWeight;

    List<Integer> p_distMap;
    protected BigDecimal linmin(List<int[]> witnessPaths, BigDecimal _minBorder, BigDecimal _maxBorder, GoalVarFuncDefinition _gvfd){
        BigDecimal ax, xx, xmin;
        n = p.size();
        Df1dim df1dim = new Df1dim(p, xi, witnessPaths, p_distMap, m_probWeight, m_relPathProbWeight, _minBorder, _maxBorder, _gvfd);

        //initial values for bracketing search
        ax = new BigDecimal(0);
        xx = new BigDecimal("10e11");

        DBrent dBrent = new DBrent();
        dBrent.bracket(ax, xx, witnessPaths, df1dim);

        xmin = dBrent.minimize(df1dim);

//        System.out.println("Call DLine linmin with scalar: " + xmin);



        // update probability vector
        BigDecimal tmpSum = BigDecimal.ZERO;
        for(int i=0; i < n; i++) {
//            System.out.print("i: " + i + " xi:= " + xi[i].setScale(16, RoundingMode.HALF_EVEN).toString() + "  --  ");
            xi[i] = xi[i].multiply(xmin);
            tmpSum = tmpSum.add(xi[i].abs());
//            System.out.print(xi[i].setScale(9, RoundingMode.HALF_EVEN).toString() + "\n");
        }
        for(int i=0; i < n; i++) {
//TODO catch division by zero by purpose
            xi[i] = xi[i].divide(tmpSum,MathContext.DECIMAL128);
//            tmpSum.add(xi[i]);
//            System.out.print(xi[i].setScale(9, RoundingMode.HALF_EVEN).toString() + "\n");
        }
        for(int i=0; i < n; i++) {
                if ( p.get(i).add(xi[i]).compareTo(bMin) > 0 && p.get(i).add(xi[i]).compareTo(bMax) < 0) {
                    p.set(i, p.get(i).add(xi[i]));
                } else if( p.get(i).add(xi[i]).compareTo(bMin) < 1) {
                    p.set(i, bMin);
                } else if( p.get(i).add(xi[i]).compareTo(bMax) > -1) {
                    p.set(i, bMax);
                }
//                System.out.println("pi: " + p[i].setScale(9, RoundingMode.HALF_EVEN).toString());
        }
//        System.out.println("*****************************************");
        //TODO: warum kann dise Methode negative Funktionswerte ausgeben?
        return dBrent.fmin;
    }
}
