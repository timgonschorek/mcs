package de.ovgu.cse.montecarlosimulator.optimizer;

import de.ovgu.cse.montecarlosimulator.optimizer.goalfunc.Df1dim;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

public class Dlinemethod {
    protected BigDecimal[] p = new BigDecimal[1], xi = new BigDecimal[1];
    int n;
    BigDecimal bMin = new BigDecimal(1e-9);
    BigDecimal bMax = BigDecimal.ONE.subtract(bMin);
    int[] p_distMap;
    protected BigDecimal linmin(List<int[]> witnessPaths){
        BigDecimal ax, xx, xmin;
        n = p.length;
        Df1dim df1dim = new Df1dim(p, xi, witnessPaths, this.p_distMap);

        //initial values for bracketing search
        ax = new BigDecimal(0);
        xx = new BigDecimal("10e11");

        DBrent dBrent = new DBrent();
        dBrent.bracket(ax, xx, p, witnessPaths, df1dim);

        xmin = dBrent.minimize(df1dim);

        System.out.println("Call DLine linmin with scalar: " + xmin);



        // update probability vector
        BigDecimal tmpSum = BigDecimal.ZERO;
        for(int i=0; i < n; i++) {
            System.out.print("i: " + i + " xi:= " + xi[i].setScale(16, RoundingMode.HALF_EVEN).toString() + "  --  ");
            xi[i] = xi[i].multiply(xmin);
            tmpSum = tmpSum.add(xi[i].abs());
            System.out.print(xi[i].setScale(9, RoundingMode.HALF_EVEN).toString() + "\n");
            // Nebenbedingung, dass Summe der einzelnen wichtigen p nicht kleiner ist als schwellwert
        }
        for(int i=0; i < n; i++) {
            xi[i] = xi[i].divide(tmpSum,MathContext.DECIMAL128);
//            tmpSum.add(xi[i]);
            System.out.print(xi[i].setScale(9, RoundingMode.HALF_EVEN).toString() + "\n");
            // Nebenbedingung, dass Summe der einzelnen wichtigen p nicht kleiner ist als schwellwert
        }


//TODO: check this part since it was only hard coded
        //sum up relevatn probabilities
//        BigDecimal failurePathrob = p[0].add(xi[0]).multiply(p[4].add(xi[4])).multiply(p[8].add(xi[8])).multiply(p[12].add(xi[12])).multiply(p[16].add(xi[16]));
//        if (failurePathrob.compareTo(new BigDecimal("0.01")) < 0 && failurePathrob.compareTo(p[0].multiply(p[4]).multiply(p[8]).multiply(p[12]).multiply(p[16])) < 0) {
//            BigDecimal stepComplete = (p[0].multiply(p[4]).multiply(p[8]).multiply(p[12]).multiply(p[16])).subtract(failurePathrob);
//            BigDecimal factor = BigDecimal.ONE.subtract((new BigDecimal("0.01").subtract(failurePathrob)).divide(stepComplete, MathContext.DECIMAL128));
//            System.out.println("\n\rfactor: " + factor);
//            for(int j=0; j < n; j++){
//                xi[j] = xi[j].multiply(factor.abs(), MathContext.DECIMAL128);
//            }
        //}

        for(int i=0; i < n; i++) {
                if ( p[i].add(xi[i]).compareTo(bMin) > 0 && p[i].add(xi[i]).compareTo(bMax) < 0) {
                    p[i] = p[i].add(xi[i]);
                } else if( p[i].add(xi[i]).compareTo(bMin) < 1) {
                    p[i] = bMin;
                } else if( p[i].add(xi[i]).compareTo(bMax) > -1) {
                    p[i] = bMax;
                }
                System.out.println("pi: " + p[i].setScale(9, RoundingMode.HALF_EVEN).toString());
        }
        System.out.println("*****************************************");
        return dBrent.fmin;
    }
}
