package de.ovgu.cse.montecarlosimulator.res.optimizer.goalfunc;

import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * \brief This class implements the heuristic function that is minimized during optimization.
 */
public class Df1dim implements Idf1dim{
    BigDecimal[] xi, xt, dft;
    List<BigDecimal> p;
    List<Integer> p_distMap;
    int n;
    List<int[]> witnessPaths;

    BigDecimal m_probWeight;
    BigDecimal[] m_relPathProbWeigths;
    /**
     * \brief constructor
     * @param pp
     * @param xii
     * @param witnessPaths
     * @param distMap
     */
    public Df1dim(List<BigDecimal> pp, BigDecimal[] xii, List<int[]> witnessPaths, List<Integer> distMap, BigDecimal _probWeight, BigDecimal[] _relPathProbWeigths){
        this.p = pp;
        this.xi = xii;
        n = pp.size();
        xt = new BigDecimal[n];
        dft = new BigDecimal[n];
        this.witnessPaths = witnessPaths;
        this.p_distMap = distMap;

        this.m_probWeight = _probWeight.pow(2);
        this.m_relPathProbWeigths = _relPathProbWeigths;
    }

    /**
     * \brief calculates the function value based on the scalar that is multiplied with each probability vector value
     *
     * @param scalar  multiplier for the function computation
     * @return  heuristic function value with respect to the actual probability vector value and the scalar
     */
    public BigDecimal funcd(BigDecimal scalar){
        for(int i=0; i < n; i++){
//            System.out.println("p[" + i + "] = " + p[i] + " --- x[" + i + "] = " + xi[i]);
            BigDecimal xtTemp =  p.get(i).add(scalar.multiply(xi[i]));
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
        return GoalVarFuncDefinition.funVariance(p, Arrays.asList(xt), witnessPaths, this.m_relPathProbWeigths);//.subtract(this.m_probWeight);//subtract(new BigDecimal("6.760887345657626E-16"));//.subtract(new BigDecimal("1.0487882347E-9"));//.subtract(new BigDecimal("8.7499E-16"));//.subtract(new BigDecimal("0.3455802"));
    }

    /**
     * \brief computes the derivative of the function as sum of the partial derivatives of our heuristic function
     *
     * @param scalar multiplier for the direction vector
     * @return  sum of the partial derivatives of the heuristic function
     */
    public BigDecimal dfuncd(BigDecimal scalar){
        BigDecimal df1 = BigDecimal.ZERO;
        this.dft = GoalVarFuncDefinition.dfunVariance(p, Arrays.asList(xt), witnessPaths, this.p_distMap, this.m_relPathProbWeigths);
        for (int i=0; i < n; i++){
            df1 = df1.add(this.dft[i].multiply(this.xi[i]));
        }
        return df1;
    }
}