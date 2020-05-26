package de.ovgu.cse.montecarlosimulator.res.optimizer.goalfunc;

import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;
import de.ovgu.cse.montecarlosimulator.res.optimizer.MathHelper;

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
    //min border for the prob optimization
    protected BigDecimal m_minBorder;
    //max border for the prob optimization
    protected BigDecimal m_maxBorder;
    BigDecimal m_probWeight;
    BigDecimal[] m_relPathProbWeigths;

    GoalVarFuncDefinition m_gvfd;
    /**
     * \brief constructor
     * @param pp
     * @param xii
     * @param witnessPaths
     * @param distMap
     */
    public Df1dim(List<BigDecimal> pp, BigDecimal[] xii, List<int[]> witnessPaths, List<Integer> distMap, BigDecimal _probWeight, BigDecimal[] _relPathProbWeigths, BigDecimal _minBorder, BigDecimal _maxBorder, GoalVarFuncDefinition _gvfd){
        this.p = pp;
        this.xi = xii;
        n = pp.size();
        xt = new BigDecimal[n];
        dft = new BigDecimal[n];
        this.witnessPaths = witnessPaths;
        this.p_distMap = distMap;

        this.m_probWeight = _probWeight.pow(2);
        this.m_relPathProbWeigths = _relPathProbWeigths;

        this.m_maxBorder = _maxBorder;
        this.m_minBorder = _minBorder;

        this.m_gvfd = _gvfd;
    }

    /**
     * \brief calculates the function value based on the scalar that is multiplied with each probability vector value
     *
     * @param scalar  multiplier for the function computation
     * @return  heuristic function value with respect to the actual probability vector value and the scalar
     */
    public BigDecimal funcd(BigDecimal scalar){
        for(int i=0; i < n; i++){
            // xtTemp =  //p.get(i).add(scalar.multiply(xi[i]));
            xt[i] = calcNormProbOffset(scalar.multiply(xi[i]), p.get(i));
//            if (xtTemp.compareTo(BigDecimal.ZERO) < 0 ){
//               xt[i] = xtTemp.subtract(new BigDecimal(xtTemp.intValue()));
//                if(xt[i].compareTo(BigDecimal.ZERO) == 0){
//                    xt[i]=new BigDecimal("1e-9");
//                }
//            }
//            else if (xtTemp.compareTo(BigDecimal.ONE) > 0 ){
//                xt[i] = BigDecimal.ONE.subtract(xtTemp.subtract(new BigDecimal(xtTemp.intValue())));
//                if(xt[i].compareTo(BigDecimal.ONE) == 0){
//                    xt[i]=new BigDecimal("0.999999999");
//                }
//            }else{
//                xt[i] = xtTemp;
//            }
//            if(xt[i].compareTo(BigDecimal.ZERO) == 0){
//                System.out.println("Zero in Df1Dim");
//            }
        }
 //       System.out.println("scalar: " + scalar.setScale(9, RoundingMode.HALF_DOWN) + "\n");// + " --- p[" + i + "] = " + p[i] + " --- x[" + i + "] = " + xi[i] + " --- xt[" + i + "] = " + xt[i]);
        return null;
//        return this.m_gvfd.funVariance(p, Arrays.asList(xt), witnessPaths, this.m_relPathProbWeigths).subtract(this.m_probWeight);//subtract(new BigDecimal("6.760887345657626E-16"));//.subtract(new BigDecimal("1.0487882347E-9"));//.subtract(new BigDecimal("8.7499E-16"));//.subtract(new BigDecimal("0.3455802"));
    }
    private BigDecimal calcNormProbOffset(BigDecimal _offset, BigDecimal _p) {
        BigDecimal tmpProb = _p.add(_offset);

        // if the probability is less than ZERO, we go to the right with even numbers and to the left with odd numbers
        if (tmpProb.compareTo(BigDecimal.ZERO) <= 0) {
            if((tmpProb.intValue() & 1) == 1){ //odd number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ONE.subtract(tmpProb);
            }else{ //even number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ZERO.add(tmpProb);
            }
            // if the probability is greater than ONE, we go to the right with odd numbers and to the left with even numbers
        } else if (tmpProb.compareTo(BigDecimal.ONE) >= 0) {
            if((tmpProb.intValue() & 1) == 1){ //odd number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ZERO.add(tmpProb);
            }else{ //even number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ONE.subtract(tmpProb);
            }
        }  else { //if we don't have to manipulate the offset result save the last comparison
            return tmpProb;
        }

        //check whether we are between ONE\ZERO and the borders, i.e., outside the borders
        if (tmpProb.compareTo(m_minBorder) <= 0) {
            return m_minBorder;
        } else if (tmpProb.compareTo(m_maxBorder) >= 0) {
            return m_maxBorder;
        } else{
            return tmpProb;
        }
    }
    /**
     * \brief computes the derivative of the function as sum of the partial derivatives of our heuristic function
     *
     * @param scalar multiplier for the direction vector
     * @return  sum of the partial derivatives of the heuristic function
     */
    public BigDecimal dfuncd(BigDecimal scalar){
        BigDecimal df1 = BigDecimal.ZERO;
//        this.dft = this.m_gvfd.dfunVariance(p, Arrays.asList(xt), witnessPaths, this.p_distMap, this.m_relPathProbWeigths);
        for (int i=0; i < n; i++){
            df1 = df1.add(this.dft[i].multiply(this.xi[i]));
        }
        return df1;
    }
}