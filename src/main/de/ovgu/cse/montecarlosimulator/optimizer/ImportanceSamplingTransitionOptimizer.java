package de.ovgu.cse.montecarlosimulator.optimizer;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Arrays;
import java.util.List;

/**
 * 
 * this class holds all the variables and methods needed to calculate the new
 * transition probabilities needed to execute a MonteCarlo simulation with
 * ImportanceSampling
 * 
 * @author Dirk Schomburg
 *
 */
public class ImportanceSamplingTransitionOptimizer {
	public final static MathContext PROBABILITY_CONTEXT = MathContext.DECIMAL128;
			
    // definition of the mathematical problem:

    private int dimensionOfPVector = -1; // general dimension for the input and output vectors p,
                        // pm, pl, pv and ps

    private BigDecimal[] p = null; // vector with all probabilities from the
                               // original model

    private int[] pv = null; // all those indices with probabilities from the
                             // same
                             // distribution have the same integer value in
                             // this vector
                             // the numbers starting with 1 up to the numbers
                             // of
                             // distributions must used

    private int[] pl = null; // each component of this vector indicates, if the
                             // corresponding
                             // new transition probability can get changed at
                             // all.
                             // pl[i]=0 means ps[i]=p[i]
                             // pl[i]=1 means ps[i] can get different values
                             // than p[i]

    private double[] pm = null; // vector with minimal values. The calculation
                                // will not
                                // deliver smaller new values for the
                                // ImportanceSampling

    private List<List<Integer>> pt = null; // table of indices of those
                                           // probabilities from p[] or
    // ps[], which contributed to the total path probability
    // Index start with 0
    // the dimensions will extracted from the given array
    // Each row represents one hazard path

    private int[][] pt2 = null; // table of indices of those probabilities from
                                // p[] or
                                // ps[], which contributed to the total path
                                // probability
                                // Index start with 0
                                // the dimensions will extracted from the given
                                // array
                                // Each row represents one non-hazard path

    private double weight = 0; // weight, how much the part from the non
                               // hazard-paths
                               // weight again the part from the hazard-paths

    // additional parameters which are needed for the algorithm:

    private int maxiter = 10; // Maximal number of iterations which are done,
                               // if no other stop criteria occur

    private double epsL = 1e-15; // minimal distance from the middle point in
                                // minimum-bracketing from 0 or 1
    private BigDecimal epsF = new BigDecimal( "1e-100"); // minimal allowed square of the modified
                                 // gradient dF
    private double epsG = 1e-15; // minimal length in the golden section search
    private double epsP = 1e-8; // minimal allowed difference from 1.0 from a
                                 // sum of probabilities in a distribution
                                 // hint: double has machine precision 15
                                 // digits (52 bits in the mantissa)

    // dimensions which gets extracted from the given input array

    private int numberOfPathsInPt = -1; // number of paths given in the table pt[][], the value
                        // gets extracted from pt[][]
    private int generalPathLength = -1; // general path length(times the number of components in
                        // the VECS model),
                        // the value gets extracted from pt[][]

    private int m2 = -1; // number of paths given in the table pt2[][], the
                         // value gets extracted from pt2[][]
    private int l2 = -1; // general path length(times the number of components
                         // in the VECS model),
                         // the value gets extracted from pt2[][]

    // output, or results from the calculation:

    private BigDecimal[] ps = null; // result vector with all probabilities to use
                                // later in
                                // the MonteCarloSimulation with
                                // ImportanceSampling

    private String log = ""; // report from the calculation

    // input functions for defining the mathematical problem
    // some formal input error gets checked within them

    public void setepsF(BigDecimal epsF) {
        this.epsF = epsF;
    }

    public void Init(int n) {
        this.dimensionOfPVector = n;
    }

    public void setP(double[] p) {
    	BigDecimal[] p_new = new BigDecimal[p.length];
    	for (int i = 0; i< p.length; i++) {
    		p_new[i] = new BigDecimal(Double.toString(p[i]));
    	}
        this.p = p_new;
    }

    public void setP(BigDecimal[] p) {
        BigDecimal[] p_new = new BigDecimal[p.length];
        for (int i = 0; i< p.length; i++) {
            p_new[i] = p[i].add(new BigDecimal(0));
        }
        this.p = p_new;
    }

    public void setPv(int[] pv) {
        this.pv = pv;
    }

    public void setPl(int[] pl) {
        this.pl = pl;
    }

    public void setPm(double[] pm) {
        this.pm = pm;
    }

    public void setPt(List<List<Integer>> new_pt) {
        this.numberOfPathsInPt = new_pt.size();
        int max = 0;
        for (List<Integer> new_list : new_pt) {
            if (new_list.size() > max) {
                max = new_list.size();
            }
        }
        this.generalPathLength = max;
        this.pt = new_pt;
    }

    public void setPt2(int[][] pt2) {
        this.m2 = pt2.length;
        this.l2 = pt2[0].length;
        this.pt2 = pt2;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    // input functions to set the parameters for the algorithm and output
    // functions to check there value

    public void setMaxiter(int maxiter) {
        this.maxiter = 25;
    }

    public int getMaxiter() {
        return maxiter;
    }

    public void setEpsL(double epsL) {
        this.epsL = epsL;
    }

    public double getEpsL() {
        return epsL;
    }

    public void setEpsF(BigDecimal epsF) {
        this.epsF = epsF;
    }

    public BigDecimal getEpsF() {
        return epsF;
    }

    public void setEpsG(double epsG) {
        this.epsG = epsG;
    }

    public double getEpsG() {
        return epsG;
    }

    public void setEpsP(double epsP) {
        this.epsP = epsP;
    }

    public double getEpsP() {
        return epsP;
    }

    // check input

    public void checkinput() {
        int i, j, k, l;
        BigDecimal h;

        // check general dimension value
        if (this.dimensionOfPVector <= 0)
            throw new IllegalArgumentException("The general dimension n needs to be greater 0!");

        // check existence
        if (this.p == null)
            throw new IllegalArgumentException("The input p is not set!");
        if (this.pv == null)
            throw new IllegalArgumentException("The input pv is not set!");
        if (this.pl == null)
            throw new IllegalArgumentException("The input pl is not set!");
        if (this.pm == null)
            throw new IllegalArgumentException("The input pm is not set!");
        if (this.pt == null)
            throw new IllegalArgumentException("The input pt is not set!");
        if (this.weight != 0.0)
            if (this.pt2 == null)
                throw new IllegalArgumentException("The input pt2 is not set and Weight is not equal zero!");

        // check dimensions
        if (this.p.length != this.dimensionOfPVector)
            throw new IllegalArgumentException("Dimension of p needs to be equal to n!");
        if (this.pv.length != this.dimensionOfPVector)
            throw new IllegalArgumentException("Dimension of pv needs to be equal to n!");
        if (this.pl.length != this.dimensionOfPVector)
            throw new IllegalArgumentException("Dimension of pl needs to be equal to n!");
        if (this.pm.length != this.dimensionOfPVector)
            throw new IllegalArgumentException("Dimension of pm needs to be equal to n!");
        if (this.pt.size() != this.numberOfPathsInPt)
            throw new IllegalArgumentException("number of path in pt needs to be equal to m!");
        // for (i = 0; i < this.m; i++)
        // if (this.pt[i].length != this.l)
        // throw new IllegalArgumentException("Length of all paths in pt needs
        // to be l!");

        if (this.weight != 0.0) {
            if (this.pt2.length != this.m2)
                throw new IllegalArgumentException(
                        "number of path in pt2 needs to be equal to m2 and Weight is not equal zero!");
            for (i = 0; i < this.m2; i++)
                if (this.pt2[i].length != this.l2)
                    throw new IllegalArgumentException(
                            "Length of all paths in pt needs to be l2 and Weight is not equal zero!");
        }

        // check ranges of values
        // p
        for (i = 0; i < this.dimensionOfPVector; i++)
            if ((this.p[i].doubleValue() < 0.0) || (this.p[i].doubleValue() > 1.0))
                throw new IllegalArgumentException("all values of p needs to be in the range 0.0 to 1.0!");
        // pv
        i = 0;
        j = 0;
        k = 0;
        l = 0;
        for (i = 0; i < k + this.dimensionOfPVector + 1; i++) {
            if (this.pv[i % this.dimensionOfPVector] == j + 1) {
                j++;
                k = i;
            }
            if (this.pv[i % this.dimensionOfPVector] > l)
                l = this.pv[i % this.dimensionOfPVector];
        }
        if (j != l)
            throw new IllegalArgumentException("values need to be from 1 to number of distributions only!");
        // pl
        for (i = 0; i < this.dimensionOfPVector; i++)
            if ((this.pl[i] != 0) && (this.pl[i] != 1))
                throw new IllegalArgumentException("All values of pl must be either 1 or 0!");
        // pm
        for (i = 0; i < this.dimensionOfPVector; i++)
            if ((this.pm[i] < 0.0) || (this.pm[i] > 1.0))
                throw new IllegalArgumentException("all values of pm need to be in the range 0.0 to 1.0!");
        // pt
        for (i = 0; i < this.numberOfPathsInPt; i++)
            for (j = 0; j < this.generalPathLength; j++)
                if ((this.pt.get(i)
                        .get(j) < 0)
                        || (this.pt.get(i)
                                .get(j) >= this.dimensionOfPVector))
                    throw new IllegalArgumentException(
                            "values in pt need to be in the range 0 to dim probabilityvector -1!");

        // pt2
        if (this.weight != 0.0) {
            for (i = 0; i < this.m2; i++)
                for (j = 0; j < this.l2; j++)
                    if ((this.pt2[i][j] < 0) || (this.pt2[i][j] >= this.dimensionOfPVector))
                        throw new IllegalArgumentException(
                                "values in pt2 needs to be in the range 0 to dim probabilityvector -1!");

        }

        // check consistency
        // p, pv
        for (i = 1, k = 0; k == 0; i++) {
            h = BigDecimal.ZERO;
            k = 1;
            for (j = 0; j < this.dimensionOfPVector; j++)
                if (this.pv[j] == i) {
                    k = 0;
                    h = h.add(this.p[j]);
                }
            if ((k == 0) && (Math.abs(h.doubleValue() - 1.0) > this.epsP))
                throw new IllegalArgumentException("values in p from the same distribution " + i + " did sum up to " + h
                        + " which is not 1.0 with error less than epsP!");
        }
        // p, pm, pl
        for (i = 0; i < this.dimensionOfPVector; i++)
            if (this.pl[i] == 1)
                if (this.pm[i] > this.p[i].doubleValue())
                    throw new IllegalArgumentException(
                            "for all changeble probapilities (pl[i]==1) needs to be pm[i]<p[i]!");

    }

    // help functions for the calculation

    /**
     * calculate the function value for the optimization goal. In this context, this is p_origin / p_sampled
     * @param ps    vector containing current transitioin probabilities
     * @return  return the function value corresponding to the passed probability vector
     */
    public BigDecimal FUNC(BigDecimal[] ps) { // public only for testfunction
        BigDecimal F, pathRatioL, h2;
        int i, j;

        F = BigDecimal.ZERO;
        for (i = 0; i < this.numberOfPathsInPt; i++) { // i goes from 0 to the number of paths
            pathRatioL = BigDecimal.ONE;
            for (j = 0; j < this.generalPathLength; j++) { // j goes from 0 to the length of
                                           // paths minus one ( times the
                                           // number of components in the
                                           // VECS-model)
//            	BigDecimal pval = this.p[this.pt.get(i)
//                                         .get(j)];
                BigDecimal pval = this.p[j].pow(this.pt.get(i).get(j));
                BigDecimal psval = ps[j].pow(this.pt.get(i).get(j));

                pathRatioL = pathRatioL.multiply(pval.multiply(pval, PROBABILITY_CONTEXT).divide(psval, PROBABILITY_CONTEXT), PROBABILITY_CONTEXT);
            }
            F = F.add(pathRatioL);
        }
        if (this.weight != 0.0) {
            assert false;
            for (i = 0; i < this.m2; i++) { // i goes from 0 to the number of
                                            // paths
                h2 = new BigDecimal(Double.toString(this.weight));
                for (j = 0; j < this.l2; j++) { // j goes from 0 to the length
                                                // of paths minus one ( times
                                                // the
                                                // number of components in the
                                                // VECS-model)
                    h2 = h2.multiply(ps[this.pt2[i][j]], PROBABILITY_CONTEXT);
                }
                F = F.add(h2);
            }
        }
        return F;
    }

    public BigDecimal[] dFUNCdps(BigDecimal[] ps) { // public only for testfunction
        BigDecimal[] dF = new BigDecimal[this.dimensionOfPVector];
        BigDecimal[] S = new BigDecimal[this.numberOfPathsInPt];
        BigDecimal[][] r = new BigDecimal[this.numberOfPathsInPt][this.dimensionOfPVector];
        BigDecimal[] S2 = null;
        BigDecimal[][] r2 = null;
        BigDecimal h;
        int i, j, k;

        // calc S
        for (i = 0; i < this.numberOfPathsInPt; i++) { // i goes from 0 to the number of paths
            S[i] = new BigDecimal("-1.0");
            for (j = 0; j < this.generalPathLength; j++) { // j goes from 0 to the length of
                                           // paths minus one ( times the
                                           // number of components in the
                                           // VECS-model)
//            	BigDecimal pval = this.p[this.pt.get(i)
//                                         .get(j)];
//            	BigDecimal psval = ps[this.pt.get(i)
//                                      .get(j)];
//
                BigDecimal pval = this.p[j].pow(this.pt.get(i).get(j));
                BigDecimal psval = ps[j].pow(this.pt.get(i).get(j));

//                if (this.pt.get(i)
//                        .get(j) == 59) {
////            		System.out.println("59pval " + pval);
////            		System.out.println("59psval " + psval);
////            		System.out.println("59sval " + pval.multiply(pval, PROBABILITY_CONTEXT).divide(psval, PROBABILITY_CONTEXT));
//            	}
            	S[i] = S[i].multiply(pval.multiply(pval, PROBABILITY_CONTEXT).divide(psval, PROBABILITY_CONTEXT), PROBABILITY_CONTEXT);
            }
        }
        // calc r
        for (i = 0; i < this.numberOfPathsInPt; i++) {
            for (j = 0; j < this.dimensionOfPVector; j++) {
                r[i][j] = BigDecimal.ZERO;
            }

            for (j = 0; j < this.generalPathLength; j++) {

                h = BigDecimal.ONE;
                for (k = 0; k < this.generalPathLength; k++) {
                    if (k != j) {
                        h = h.multiply(ps[this.pt.get(i)
                                .get(k)], PROBABILITY_CONTEXT);
                    }
                }
                r[i][this.pt.get(i)
                        .get(j)] = r[i][this.pt.get(i)
                                         .get(j)].add(h);
                if (this.pt.get(i)
                        .get(j) == 59) {
            		//System.out.println("59h " + h);
            	}
            }
        }
        // product from S and r
        for (k = 0; k < this.dimensionOfPVector; k++) {
            dF[k] = BigDecimal.ZERO;
            for (i = 0; i < this.numberOfPathsInPt; i++) {
            	dF[k] = dF[k].add(S[i].multiply(r[i][k], PROBABILITY_CONTEXT));
//            	if (k==59) {
//            		//System.out.println("59rik " + S[i].multiply(r[i][k], PROBABILITY_CONTEXT) + " rik " + r[i][k] + " S " + S[i]);
//            	}
//            	if (k== 60) {
//                    //System.out.println("60rik " + S[i].multiply(r[i][k], PROBABILITY_CONTEXT) + " rik " + r[i][k] + " S " + S[i]);
            	}
            }
        }
        
//        System.out.println("59df " + dF[59]);
//        System.out.println("60df " + dF[60]);
        
        // if weight != 0 than add part from the non-hazard-paths
        if (this.weight != 0.0) {
            S2 = new BigDecimal[this.m2];
            r2 = new BigDecimal[this.m2][this.dimensionOfPVector];

            // calc S2
            for (i = 0; i < this.numberOfPathsInPt; i++) { // i goes from 0 to the number of
                                           // paths
                S[i] = new BigDecimal(Double.toString(this.weight));
            }
            // calc r2
            for (i = 0; i < this.m2; i++) {
                for (j = 0; j < this.dimensionOfPVector; j++) {
                    r2[i][j] = BigDecimal.ZERO;
                }

                for (j = 0; j < this.l2; j++) {

                    h = BigDecimal.ONE;
                    for (k = 0; k < this.l2; k++) {
                        if (k != j) {
                            h = h.multiply(ps[this.pt2[i][k]], PROBABILITY_CONTEXT);
                        }
                    }
                    r2[i][this.pt2[i][j]] = r2[i][this.pt2[i][j]].add(h);

                }
            }
            // add product from S2 and r2
            for (k = 0; k < this.dimensionOfPVector; k++) {
                for (i = 0; i < this.m2; i++)
                    dF[k] = dF[k].add(S2[i].multiply(r2[i][k], PROBABILITY_CONTEXT));
            }

        }
        //System.out.println("");

        return dF;
    }

    private BigDecimal[] just_keep_allnorm(BigDecimal[] dF) { // and use the vector
                                                      // this.pv
        int i;
        int maxpv = 0;
        int[] anzpv;
        BigDecimal[] sumdF;
        BigDecimal rdF[] = new BigDecimal[this.dimensionOfPVector];

        for (i = 0; i < this.dimensionOfPVector; i++)
            rdF[i] = dF[i]; // copy dF

        for (i = 0; i < this.dimensionOfPVector; i++)
            if (this.pv[i] > maxpv)
                maxpv = this.pv[i]; // get number of distributions

        anzpv = new int[maxpv + 1];
        sumdF = new BigDecimal[maxpv + 1];

        for (i = 1; i <= maxpv; i++) {
            anzpv[i] = 0;
            sumdF[i] = BigDecimal.ZERO;
        }
        for (i = 0; i < this.dimensionOfPVector; i++) {
            anzpv[this.pv[i]]++; // count the number ob entries per distribution
            sumdF[this.pv[i]] =  sumdF[this.pv[i]].add(dF[i]); // add up all the values from the same
                                        // distribution
        }
        for (i = 0; i < this.dimensionOfPVector; i++) {
        	BigDecimal sumdFValue = sumdF[this.pv[i]];
        	BigDecimal divisor = new BigDecimal(anzpv[this.pv[i]]);
        	BigDecimal subtrahend = sumdF[this.pv[i]].divide(new BigDecimal(anzpv[this.pv[i]]), PROBABILITY_CONTEXT);
            rdF[i] = rdF[i].subtract(subtrahend); // subtract the
                                                               // average
                                                               // according to
                                                               // the
                                                               // distribution
        } // to make the sum zero.
        return rdF;
    }

    private BigDecimal[] keep_allnorm(BigDecimal[] dF, int[] pl) {
        int i, j;
        int maxpv = 0;
        int[] anzpv;
        BigDecimal[] sumdF;
        BigDecimal rdF[] = new BigDecimal[this.dimensionOfPVector];

        for (i = 0; i < this.dimensionOfPVector; i++)
            rdF[i] = dF[i];

        for (i = 0; i < this.dimensionOfPVector; i++)
            if (this.pv[i] > maxpv)
                maxpv = this.pv[i];

        anzpv = new int[maxpv + 1];
        sumdF = new BigDecimal[maxpv + 1];
        for (i = 1; i <= maxpv; i++) {
            anzpv[i] = 0;
            sumdF[i] = BigDecimal.ZERO;
        }
        for (i = 0; i < this.dimensionOfPVector; i++)
            if (pl[i] != 0) {
                anzpv[this.pv[i]]++;
                sumdF[this.pv[i]] = sumdF[this.pv[i]].add(dF[i]);
            }

        for (i = 0; i < this.dimensionOfPVector; i++)
            if (anzpv[this.pv[i]] <= 1)
                rdF[i] = BigDecimal.ZERO;

        for (i = 1; i <= maxpv; i++) // iteration through all transition
                                     // distributions
            if (anzpv[i] > 1) // continue only, if number of changeable
                              // probabilities of this transition is greater 1
                for (j = 0; j < this.dimensionOfPVector; j++) // iteration through all transition
                                             // probabilities
                    if (this.pv[j] == i) { // do the following only for the
                                           // distribution i
                        if (pl[j] != 0) { // do the following only if they are
                                          // allowed to change
                        	rdF[j] = rdF[j].subtract((sumdF[i].divide(new BigDecimal(anzpv[i]), PROBABILITY_CONTEXT)));
                        } else { // now those which are not allowed to change
                            rdF[j] = BigDecimal.ZERO;
                        }
                    }

        return rdF;
    }

    // main function to do the calculation

    public void ExcuteCalculation() {
        this.log = "";
        int i, j;
        int maxj, Flag;
        BigDecimal maxl, intersect, med;
        BigDecimal x0, x1, x2, x3, f1, f2;

        BigDecimal R = new BigDecimal("0.61803399"); // golden ratio
        BigDecimal C =  BigDecimal.ONE.subtract(R);
        BigDecimal h, alpha, sp;

        boolean finish = false;

        BigDecimal[] a_ps = new BigDecimal[this.dimensionOfPVector];
        BigDecimal aF;
        BigDecimal[] dF;// = new BigDecimal[this.dimensionOfPVector];
        BigDecimal[] c_ps = new BigDecimal[this.dimensionOfPVector];
        BigDecimal cF;
        BigDecimal[] c_dF;// = new BigDecimal[this.dimensionOfPVector];
        BigDecimal[] b_ps = new BigDecimal[this.dimensionOfPVector];
        BigDecimal bF;
        BigDecimal[] b_dF;// = new BigDecimal[this.dimensionOfPVector];

        int[] border = new int[this.dimensionOfPVector];
        int[] plR = new int[this.dimensionOfPVector];

        checkinput();

        //for (i = 0; i < this.dimensionOfPVector; i++) {
            a_ps = this.p.clone(); // start initialization
        //}

        for (i = 0; i < this.maxiter; i++) {
            this.log += "\n\ndo main iteration step no.:" + i;

            this.log += "\na_ps= (";
            for (j = 0; j < this.dimensionOfPVector; j++)
                this.log += a_ps[j].doubleValue() + " ";
            this.log += ")";

            aF = FUNC(a_ps); // calculate the current minimization target function value

            this.log += "\naF= " + aF;

            dF = dFUNCdps(a_ps); // calculate the gradient

            this.log += "\ndF = (";
            for (j = 0; j < this.dimensionOfPVector; j++)
                this.log += dF[j].doubleValue() + " ";
            this.log += ")";

            // 1) Projection on constrain hyperspace

            b_dF = just_keep_allnorm(dF);

            this.log += "\nb_dF= (";
            for (j = 0; j < this.dimensionOfPVector; j++)
                this.log += b_dF[j].doubleValue() + " ";
            this.log += ")";

            // 2) test if a_ps is on the border

            for (j = 0; j < this.dimensionOfPVector; j++) { // where is a_ps on the border?
                if (a_ps[j].doubleValue() - this.pm[j] <= 0.0)
                    border[j] = 1; // here 1 if it is on the border
                else
                    border[j] = 0; // here 0 if it is not on the border
            }

            // 3) if border than plR -> 0

            for (j = 0; j < this.dimensionOfPVector; j++) { // where points -b_dF outward and
                                           // a_ps
                                           // is on the border?
                if ((border[j] == 1) && (b_dF[j].doubleValue() > 0.0))
                    plR[j] = 0; // if yes, than set plR to 0
                else
                    plR[j] = 1;
            }

            this.log += "\nplR1= (";
            for (j = 0; j < this.dimensionOfPVector; j++)
                this.log += plR[j] + " ";
            this.log += ")";

            // 4) if border or pl==0 -> plR ->0 // this are now the directions
            // which must not change -> dF ->0

            for (j = 0; j < this.dimensionOfPVector; j++)
                if (this.pl[j] == 0)
                    plR[j] = 0;

            this.log += "\nplR2= (";
            for (j = 0; j < this.dimensionOfPVector; j++)
                this.log += plR[j] + " ";
            this.log += ")";

            // 5.1) Projektion on constrain and active border and loced directions

            dF = keep_allnorm(dF, plR);

            this.log += "\ndF4= (";
            for (j = 0; j < this.dimensionOfPVector; j++)
                this.log += dF[j] + " ";
            this.log += ")";

            h = BigDecimal.ZERO;
            for (j = 0; j < this.dimensionOfPVector; j++)
                h = h.add(dF[j].multiply(dF[j], PROBABILITY_CONTEXT)); // calculates the scalar product from the

            this.log += "\ndF*dF = " + h;

            if (h.compareTo(this.epsF) == -1) {
                this.log += "\n\nStop Iteration because:dF*dF too small!\n";
                finish = true;
                break;
            }

            // 5.2) now search intersection with borders
            // because if sum_i dF[i] = 0.0 there must be an intersection
            maxl = BigDecimal.ZERO;
            maxj = -1;
            for (j = 0; j < this.dimensionOfPVector; j++) {
                if ((dF[j].doubleValue() == 0.0) || (border[j] == 1))
                    continue;
                // intersect = df / (a_ps[j] - pm[j])
                intersect = dF[j].divide(a_ps[j].subtract(new BigDecimal(Double.toString(this.pm[j]))), PROBABILITY_CONTEXT);
                if (intersect.doubleValue() > maxl.doubleValue()) {
                    maxl = intersect;
                    maxj = j;
                }

            }
            if (maxj == -1) {

                this.log += "\n\n Iteration Stop because: no p left, which can get changed!\n";
                finish = true;
                break;

            } else {
                this.log += "\n intersection with the border, check if minim is bejond the border!\n";

                alpha = BigDecimal.ONE.divide(maxl, PROBABILITY_CONTEXT);
                this.log += "\nalpha=" + alpha;

                for (j = 0; j < this.dimensionOfPVector; j++)
                	// c_ps(j) = a_ps(j) - alpha * df(j)
                    c_ps[j] = a_ps[j].subtract(alpha.multiply(dF[j], PROBABILITY_CONTEXT), PROBABILITY_CONTEXT);

                this.log += "\nborder section = c_ps= (";
                for (j = 0; j < this.dimensionOfPVector; j++) {
                    this.log += c_ps[j].doubleValue() + " ";
                }
                this.log += ")";

                // now check, if minima is bejond the border on the
                // searchedirection

                c_dF = dFUNCdps(c_ps);

                sp = BigDecimal.ZERO;

                for (j = 0; j < this.dimensionOfPVector; j++) {
                    sp = sp.add(c_dF[j].multiply(dF[j], PROBABILITY_CONTEXT), PROBABILITY_CONTEXT);
                }

                if (sp.doubleValue() > 0) {
                    this.log += "\nDo next iteration because minima on search direction is bejond the border.";
                    for (j = 0; j < this.dimensionOfPVector; j++)
                        a_ps[j] = c_ps[j];
                    continue;
                }
                cF = FUNC(c_ps);
                this.log += "\nF on border = cF=" + cF;

                // bracketing
                med = new BigDecimal("0.5"); // start in the middle
                for (j = 0; j < this.dimensionOfPVector; j++)
                    b_ps[j] = a_ps[j].subtract(med.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));

                bF = FUNC(b_ps);

                if (bF.doubleValue() <= cF.doubleValue()) {
                    Flag = 0;
                    while (bF.doubleValue() > aF.doubleValue()) {
                        med = med.multiply(new BigDecimal("0.5"), PROBABILITY_CONTEXT);

                        for (j = 0; j < this.dimensionOfPVector; j++)
                            b_ps[j] = a_ps[j].subtract(med.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));

                        bF = FUNC(b_ps);

                        if (med.doubleValue() < this.epsL) {
                            this.log += "\nSection med is to close to 0!";
                            Flag = 1;
                            break;
                        }
                    }
                    if (Flag == 1) {
                        finish = true;
                        this.log += "\n\nStop Iteration because: breacketing reveals minima is extrem close to current point!\n";
                        break;
                    }

                    x0 = BigDecimal.ZERO;
                    x1 = med;
                    x2 = med.add(C.multiply(med, PROBABILITY_CONTEXT));
                    x3 = BigDecimal.ONE; // Initialization for the golden ratio search

                } else { // bF > cF
                    Flag = 0;
                    while (bF.doubleValue() > cF.doubleValue()) {
                    	med = med.multiply(new BigDecimal("0.5"), PROBABILITY_CONTEXT);

                        for (j = 0; j < this.dimensionOfPVector; j++)
                        	b_ps[j] = c_ps[j].subtract(med.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));
                        bF = FUNC(b_ps);

                        if (med.doubleValue() < this.epsL) {
                            this.log += "\nSection med is to close to 1!";
                            Flag = 1;
                            break;
                        }
                    }
                    if (Flag == 1) {
                        for (j = 0; j < this.dimensionOfPVector; j++)
                            a_ps[j] = c_ps[j];
                        this.log += "\nDo next iteration because breacketing reveals minima extrem close to border!";
                        continue;
                    }

                    x0 = BigDecimal.ZERO;
                    x1 = BigDecimal.ONE.subtract(med).subtract(C.multiply((BigDecimal.ONE.subtract(med)),PROBABILITY_CONTEXT));
                    x2 = BigDecimal.ONE.subtract(med);
                    x3 = BigDecimal.ONE; // Initialization for the golden ratio search

                }
            }

            // now do the golden ratio search

            for (j = 0; j < this.dimensionOfPVector; j++)
            	c_ps[j] = a_ps[j].subtract(x1.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));
                //c_ps[j] = a_ps[j] - x1 * alpha * dF[j];
            f1 = FUNC(c_ps);

            for (j = 0; j < this.dimensionOfPVector; j++)
            	c_ps[j] = a_ps[j].subtract(x2.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));
            f2 = FUNC(c_ps);

            this.log += "\nStart: x1=" + x1 + "  x2=" + x2 + " f1=" + f1 + " f2=" + f2;

            while (Math.abs(x3.doubleValue() - x0.doubleValue()) > this.epsG * (Math.abs(x1.doubleValue()) + Math.abs(x2.doubleValue()))) {
                if (f2.doubleValue() < f1.doubleValue()) {
                    x0 = x1;
                    x1 = x2;
                    x2 = R.multiply(x1, PROBABILITY_CONTEXT).add(C.multiply(x3, PROBABILITY_CONTEXT));

                    f1 = f2;
                    for (j = 0; j < this.dimensionOfPVector; j++)
                    	c_ps[j] = a_ps[j].subtract(x2.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));
                        //c_ps[j] = a_ps[j] - x2 * alpha * dF[j];
                    f2 = FUNC(c_ps);

                } else {
                    x3 = x2;
                    x2 = x1;
                    x1 = R.multiply(x2, PROBABILITY_CONTEXT).add(C.multiply(x0, PROBABILITY_CONTEXT));
                    f2 = f1;

                    for (j = 0; j < this.dimensionOfPVector; j++)
                    	c_ps[j] = a_ps[j].subtract(x1.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));
                        //c_ps[j] = a_ps[j] - x1 * alpha * dF[j];
                    f1 = FUNC(c_ps);
                }
            }
            if (f2.doubleValue() < f1.doubleValue()) {
                for (j = 0; j < this.dimensionOfPVector; j++) {
                	a_ps[j] = a_ps[j].subtract(x2.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT));
                    //a_ps[j] = a_ps[j] - x2 * alpha * dF[j];
                }
                this.log += "\nEnd: x1=" + x1 + "  x2=" + x2 + " f1=" + f1 + " f2=" + f2;
                this.log += "\nstep=alpha*x2=" + x2.doubleValue() * alpha.doubleValue();
            } else {
                for (j = 0; j < this.dimensionOfPVector; j++) {
                	BigDecimal change = x1.multiply(alpha, PROBABILITY_CONTEXT).multiply(dF[j], PROBABILITY_CONTEXT);
                	a_ps[j] = a_ps[j].subtract(change);
                    //a_ps[j] = a_ps[j] - x1 * alpha * dF[j];
                }
                this.log += "\nEnd: x1=" + x1 + "  x2=" + x2 + " f1=" + f1 + " f2=" + f2;
                this.log += "\nstep=alpha*x1=" + x1.doubleValue() * alpha.doubleValue();
            }

            this.log += "\nDo next iteration because minima on current direction was found!";
        }

        if (finish != true) {
            this.log += "Too few Iteration steps!";
        }

        this.log += "\nn= " + this.dimensionOfPVector + " m= " + this.numberOfPathsInPt + " l= " + this.generalPathLength + "\nready";

        this.ps = new BigDecimal[this.dimensionOfPVector];

        for (i = 0; i < this.dimensionOfPVector; i++)

            this.ps[i] = a_ps[i];
    }

    // functions to output the result and the log string

    public BigDecimal[] getPs() {
        return ps;
    }

    public String getLog() {
        return log;
    }

}