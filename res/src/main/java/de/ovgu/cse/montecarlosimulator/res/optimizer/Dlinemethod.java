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
    List<Integer> m_lastDistPtr;

    List<Integer> p_distMap;

    protected BigDecimal linmin(List<int[]> witnessPaths, BigDecimal _minBorder, BigDecimal _maxBorder, GoalVarFuncDefinition _gvfd){
        BigDecimal ax, xx, xmin;
        n = p.size();
        Df1dim df1dim = new Df1dim(p, xi, witnessPaths, m_lastDistPtr, m_probWeight, m_relPathProbWeight, _minBorder, _maxBorder, _gvfd);

        //initial values for bracketing search
        ax = new BigDecimal(0);
        xx = new BigDecimal("10e11");

        DBrent dBrent = new DBrent();
        dBrent.bracket(ax, xx, witnessPaths, df1dim);

        xmin = dBrent.minimize(df1dim);

        // update probability vector
        BigDecimal tmpSum = BigDecimal.ZERO;
        int startDistPtr =0;
        int currentDistIdx = p_distMap.get(0);
        BigDecimal minForCentering = new BigDecimal(p.get(0).toString());
        BigDecimal shift_value = BigDecimal.ZERO;
        for(int i=0; i < n; i++) {
            xi[i] = xi[i].multiply(xmin);
            p.set(i, p.get(i).add(xi[i]));
            if(currentDistIdx != p_distMap.get(i)){
                for (int lidx= startDistPtr; lidx < i; lidx++){
                    p.set(lidx, p.get(lidx).divide(tmpSum, MathContext.DECIMAL128));
                    if(p.get(lidx).compareTo(minForCentering) == -1) {
                        minForCentering = new BigDecimal(p.get(lidx).toString());
                    }
                }
                shift_value =  minForCentering.compareTo( _minBorder ) < 0 ? minForCentering.abs(MathContext.DECIMAL128).add(_minBorder) : BigDecimal.ZERO;
                for (int lidx= startDistPtr; lidx < i; lidx++){
                    p.set(lidx, p.get(lidx).add(shift_value));
                }
                tmpSum=BigDecimal.ZERO;
                startDistPtr = i;
                currentDistIdx = p_distMap.get(i);
                minForCentering = new BigDecimal(p.get(i).toString());
            }
            tmpSum = tmpSum.add(p.get(i));
        }
        for (int lidx= startDistPtr; lidx < n; lidx++){
            p.set(lidx, p.get(lidx).divide(tmpSum, MathContext.DECIMAL128));
            if(p.get(lidx).compareTo(minForCentering) == -1) {
                minForCentering = new BigDecimal(p.get(lidx).toString());
            }
        }
        if(p.get(n-1).compareTo(minForCentering) == -1) {
            if(p.get(n-1).compareTo(minForCentering) == -1) {
                minForCentering = new BigDecimal(p.get(n-1).toString());
            }        }
        shift_value =  minForCentering.compareTo( _minBorder ) < 0 ? minForCentering.abs(MathContext.DECIMAL128).add(_minBorder) : BigDecimal.ZERO;

        for (int lidx= startDistPtr; lidx < n; lidx++){
            p.set(lidx, p.get(lidx).add(shift_value));
        }

        //      cout << sum_for_centering << endl;




        return dBrent.fmin;
    }
}
