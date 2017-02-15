package de.ovgu.cse.montecarlosimulator.optimizer;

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

    // definition of the mathematical problem:

    private int                 n       = -1;    // general
                                                 // dimension
                                                 // for the
                                                 // input and
                                                 // output
                                                 // vectors p,
                                                 // pm, pl, pv
                                                 // and ps

    private double[]            p       = null;  // vector with
                                                 // all
                                                 // probabilities
                                                 // from the
                                                 // original
                                                 // model

    private int[]               pv      = null;  // all those
                                                 // indices with
                                                 // probabilities
                                                 // from the
                                                 // same
                                                 // distribution
                                                 // have the
                                                 // same
                                                 // integer
                                                 // value in
                                                 // this vector
                                                 // the numbers
                                                 // starting
                                                 // with 1
                                                 // up to the
                                                 // numbers
                                                 // of
                                                 // distributions
                                                 // must used

    private int[]               pl      = null;  // each
                                                 // component of
                                                 // this
                                                 // vector
                                                 // indicates,
                                                 // if the
                                                 // corresponding
                                                 // new
                                                 // transition
                                                 // probability
                                                 // can get
                                                 // changed at
                                                 // all.
                                                 // pl[i]=0
                                                 // means
                                                 // ps[i]=p[i]
                                                 // pl[i]=1
                                                 // means ps[i]
                                                 // can get
                                                 // different
                                                 // values
                                                 // than p[i]

    private double[]            pm      = null;  // vector with
                                                 // minimal
                                                 // values.
                                                 // The
                                                 // calculation
                                                 // will not
                                                 // deliver
                                                 // smaller new
                                                 // values
                                                 // for the
                                                 // ImportanceSampling

    private List<List<Integer>> pt      = null;  // table of
                                                 // indices of
                                                 // those
                                                 // probabilities
                                                 // from p[] or
    // ps[], which contributed to the total path probability
    // Index start with 0
    // the dimensions will extracted from the given array
    // Each row represents one hazard path

    private int[][]             pt2     = null;  // table of
                                                 // indices of
                                                 // those
                                                 // probabilities
                                                 // from
                                                 // p[] or
                                                 // ps[], which
                                                 // contributed
                                                 // to
                                                 // the total
                                                 // path
                                                 // probability
                                                 // Index start
                                                 // with 0
                                                 // the
                                                 // dimensions
                                                 // will
                                                 // extracted
                                                 // from the
                                                 // given
                                                 // array
                                                 // Each row
                                                 // represents
                                                 // one
                                                 // non-hazard
                                                 // path

    private double              weight  = 0;     // weight, how
                                                 // much the
                                                 // part
                                                 // from the non
                                                 // hazard-paths
                                                 // weight again
                                                 // the part
                                                 // from
                                                 // the
                                                 // hazard-paths

    // additional parameters which are needed for the algorithm:

    private int                 maxiter = 200;   // Maximal
                                                 // number of
                                                 // iterations
                                                 // which are
                                                 // done,
                                                 // if no other
                                                 // stop
                                                 // criteria
                                                 // occur

    private double              epsL    = 1e-6;  // minimal
                                                 // distance
                                                 // from the
                                                 // middle point
                                                 // in
                                                 // minimum-bracketing
                                                 // from 0 or
                                                 // 1
    private double              epsF    = 1e-30; // minimal
                                                 // allowed
                                                 // square of
                                                 // the modified
                                                 // gradient dF
    private double              epsG    = 1e-10; // minimal
                                                 // length in
                                                 // the golden
                                                 // section
                                                 // search
    private double              epsP    = 1e-10; // minimal allowed difference
                                                 // from 1.0 from a
                                                 // sum of probabilities in a
                                                 // distribution
                                                 // hint: double has machine
                                                 // precision 15
                                                 // digits (52 bits in the
                                                 // mantissa)

    // dimensions which gets extracted from the given input array

    private int                 m       = -1;    // number of
                                                 // paths given
                                                 // in the
                                                 // table
                                                 // pt[][], the
                                                 // value
                                                 // gets
                                                 // extracted
                                                 // from pt[][]
    private int                 l       = -1;    // general path
                                                 // length(times
                                                 // the number
                                                 // of
                                                 // components
                                                 // in
                                                 // the VECS
                                                 // model),
                                                 // the value
                                                 // gets
                                                 // extracted
                                                 // from pt[][]

    private int                 m2      = -1;    // number of
                                                 // paths given
                                                 // in the
                                                 // table
                                                 // pt2[][], the
                                                 // value gets
                                                 // extracted
                                                 // from
                                                 // pt2[][]
    private int                 l2      = -1;    // general path
                                                 // length(times
                                                 // the number
                                                 // of
                                                 // components
                                                 // in the VECS
                                                 // model),
                                                 // the value
                                                 // gets
                                                 // extracted
                                                 // from pt2[][]

    // output, or results from the calculation:

    private double[]            ps      = null;  // result
                                                 // vector with
                                                 // all
                                                 // probabilities
                                                 // to use
                                                 // later in
                                                 // the
                                                 // MonteCarloSimulation
                                                 // with
                                                 // ImportanceSampling

    private String              log     = "";    // report from
                                                 // the
                                                 // calculation

    // input functions for defining the mathematical problem
    // some formal input error gets checked within them

    public void setepsF(double epsF) {
        this.epsF = epsF;
    }

    public void Init(int n) {
        this.n = n;
    }

    public void setP(double[] p) {
        this.p = p;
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
        this.m = new_pt.size();
        int max = 0;
        for (List<Integer> new_list : new_pt) {
            if (new_list.size() > max) {
                max = new_list.size();
            }
        }
        this.l = max;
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
        this.maxiter = maxiter;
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

    public void setEpsF(double epsF) {
        this.epsF = epsF;
    }

    public double getEpsF() {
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
        double h;

        // check general dimension value
        if (this.n <= 0)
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
        if (this.p.length != this.n)
            throw new IllegalArgumentException("Dimension of p needs to be equal to n!");
        if (this.pv.length != this.n)
            throw new IllegalArgumentException("Dimension of pv needs to be equal to n!");
        if (this.pl.length != this.n)
            throw new IllegalArgumentException("Dimension of pl needs to be equal to n!");
        if (this.pm.length != this.n)
            throw new IllegalArgumentException("Dimension of pm needs to be equal to n!");
        if (this.pt.size() != this.m)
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
        for (i = 0; i < this.n; i++)
            if ((this.p[i] < 0.0) || (this.p[i] > 1.0))
                throw new IllegalArgumentException("all values of p needs to be in the range 0.0 to 1.0!");
        // pv
        i = 0;
        j = 0;
        k = 0;
        l = 0;
        for (i = 0; i < k + this.n + 1; i++) {
            if (this.pv[i % this.n] == j + 1) {
                j++;
                k = i;
            }
            if (this.pv[i % this.n] > l)
                l = this.pv[i % this.n];
        }
        if (j != l)
            throw new IllegalArgumentException("values needs to be from 1 to number of distributions only!");
        // pl
        for (i = 0; i < this.n; i++)
            if ((this.pl[i] != 0) && (this.pl[i] != 1))
                throw new IllegalArgumentException("All values of pl must be either 1 or 0!");
        // pm
        for (i = 0; i < this.n; i++)
            if ((this.pm[i] < 0.0) || (this.pm[i] > 1.0))
                throw new IllegalArgumentException("all values of pm needs to be in the range 0.0 to 1.0!");
        // pt
        for (i = 0; i < this.m; i++)
            for (j = 0; j < this.l; j++)
                if ((this.pt.get(i)
                        .get(j) < 0)
                        || (this.pt.get(i)
                                .get(j) >= this.n))
                    throw new IllegalArgumentException(
                            "values in pt needs to be in the range 0 to dim probabilityvector -1!");

        // pt2
        if (this.weight != 0.0) {
            for (i = 0; i < this.m2; i++)
                for (j = 0; j < this.l2; j++)
                    if ((this.pt2[i][j] < 0) || (this.pt2[i][j] >= this.n))
                        throw new IllegalArgumentException(
                                "values in pt2 needs to be in the range 0 to dim probabilityvector -1!");

        }

        // check consistency
        // p, pv
        for (i = 1, k = 0; k == 0; i++) {
            h = 0.0;
            k = 1;
            for (j = 0; j < this.n; j++)
                if (this.pv[j] == i) {
                    k = 0;
                    h += this.p[j];
                }
            if ((k == 0) && (Math.abs(h - 1.0) > this.epsP))
                throw new IllegalArgumentException("values in p from the same distribution " + i + " did sum up to " + h
                        + " which is not 1.0 with error less than epsP!");
        }
        // p, pm, pl
        for (i = 0; i < this.n; i++)
            if (this.pl[i] == 1)
                if (this.pm[i] > this.p[i])
                    throw new IllegalArgumentException(
                            "for all changeble probapilities (pl[i]==1) needs to be pm[i]<p[i]!");

    }

    // help functions for the calculation

    public double FUNC(double[] ps) { // public only for testfunction
        double F, h1, h2;
        int i, j;

        F = 0;
        for (i = 0; i < this.m; i++) { // i goes from 0 to the number of paths
            h1 = 1.0;
            for (j = 0; j < this.l; j++) { // j goes from 0 to the length of
                                           // paths minus one ( times the
                                           // number of components in the
                                           // VECS-model)
                h1 *= this.p[this.pt.get(i)
                        .get(j)]
                        * this.p[this.pt.get(i)
                                .get(j)]
                        / ps[this.pt.get(i)
                                .get(j)];
            }
            F += h1;
        }
        if (this.weight != 0.0) {
            for (i = 0; i < this.m2; i++) { // i goes from 0 to the number of
                                            // paths
                h2 = this.weight;
                for (j = 0; j < this.l2; j++) { // j goes from 0 to the length
                                                // of paths minus one ( times
                                                // the
                                                // number of components in the
                                                // VECS-model)
                    h2 *= ps[this.pt2[i][j]];
                }
                F += h2;
            }
        }
        return F;
    }

    public double[] dFUNCdps(double[] ps) { // public only for testfunction
        double[] dF = new double[this.n];
        double[] S = new double[this.m];
        double[][] r = new double[this.m][this.n];
        double[] S2 = null;
        double[][] r2 = null;
        double h;
        int i, j, k;

        // calc S
        for (i = 0; i < this.m; i++) { // i goes from 0 to the number of paths
            S[i] = -1.0;
            for (j = 0; j < this.l; j++) { // j goes from 0 to the length of
                                           // paths minus one ( times the
                                           // number of components in the
                                           // VECS-model)
                S[i] *= this.p[this.pt.get(i)
                        .get(j)]
                        * this.p[this.pt.get(i)
                                .get(j)]
                        / (ps[this.pt.get(i)
                                .get(j)]
                                * ps[this.pt.get(i)
                                        .get(j)]);
            }
        }
        // calc r
        for (i = 0; i < this.m; i++) {
            for (j = 0; j < this.n; j++) {
                r[i][j] = 0.0;
            }

            for (j = 0; j < this.l; j++) {

                h = 1.0;
                for (k = 0; k < this.l; k++) {
                    if (k != j) {
                        h *= ps[this.pt.get(i)
                                .get(k)];
                    }
                }
                r[i][this.pt.get(i)
                        .get(j)] += h;

            }
        }
        // product from S and r
        for (k = 0; k < this.n; k++) {
            dF[k] = 0.0;
            for (i = 0; i < this.m; i++)
                dF[k] += S[i] * r[i][k];
        }

        // if weight != 0 than add part from the non-hazard-paths
        if (this.weight != 0.0) {
            S2 = new double[this.m2];
            r2 = new double[this.m2][this.n];

            // calc S2
            for (i = 0; i < this.m; i++) { // i goes from 0 to the number of
                                           // paths
                S[i] = this.weight;
            }
            // calc r2
            for (i = 0; i < this.m2; i++) {
                for (j = 0; j < this.n; j++) {
                    r2[i][j] = 0.0;
                }

                for (j = 0; j < this.l2; j++) {

                    h = 1.0;
                    for (k = 0; k < this.l2; k++) {
                        if (k != j) {
                            h *= ps[this.pt2[i][k]];
                        }
                    }
                    r2[i][this.pt2[i][j]] += h;

                }
            }
            // add product from S2 and r2
            for (k = 0; k < this.n; k++) {
                for (i = 0; i < this.m2; i++)
                    dF[k] += S2[i] * r2[i][k];
            }

        }

        return dF;
    }

    private double[] just_keep_allnorm(double[] dF) { // and use the vector
                                                      // this.pv
        int i;
        int maxpv = 0;
        int[] anzpv;
        double[] sumdF;
        double rdF[] = new double[this.n];

        for (i = 0; i < this.n; i++)
            rdF[i] = dF[i]; // copy dF

        for (i = 0; i < this.n; i++)
            if (this.pv[i] > maxpv)
                maxpv = this.pv[i]; // get number of distributions

        anzpv = new int[maxpv + 1];
        sumdF = new double[maxpv + 1];

        for (i = 1; i <= maxpv; i++) {
            anzpv[i] = 0;
            sumdF[i] = 0.0;
        }
        for (i = 0; i < this.n; i++) {
            anzpv[this.pv[i]]++; // count the number ob entries per distribution
            sumdF[this.pv[i]] += dF[i]; // add up all the values from the same
                                        // distribution
        }
        for (i = 0; i < this.n; i++) {
            rdF[i] -= (sumdF[this.pv[i]] / anzpv[this.pv[i]]); // subtract the
                                                               // average
                                                               // according to
                                                               // the
                                                               // distribution
        } // to make the sum zero.
        return rdF;
    }

    private double[] keep_allnorm(double[] dF, int[] pl) {
        int i, j;
        int maxpv = 0;
        int[] anzpv;
        double[] sumdF;
        double rdF[] = new double[this.n];

        for (i = 0; i < this.n; i++)
            rdF[i] = dF[i];

        for (i = 0; i < this.n; i++)
            if (this.pv[i] > maxpv)
                maxpv = this.pv[i];

        anzpv = new int[maxpv + 1];
        sumdF = new double[maxpv + 1];
        for (i = 1; i <= maxpv; i++) {
            anzpv[i] = 0;
            sumdF[i] = 0.0;
        }
        for (i = 0; i < this.n; i++)
            if (pl[i] != 0) {
                anzpv[this.pv[i]]++;
                sumdF[this.pv[i]] += dF[i];
            }

        for (i = 0; i < this.n; i++)
            if (anzpv[this.pv[i]] <= 1)
                rdF[i] = 0.0;

        for (i = 1; i <= maxpv; i++) // iteration through all transition
                                     // distributions
            if (anzpv[i] > 1) // continue only, if number of changeable
                              // probabilities of this transition is greater 1
                for (j = 0; j < this.n; j++) // iteration through all transition
                                             // probabilities
                    if (this.pv[j] == i) { // do the following only for the
                                           // distribution i
                        if (pl[j] != 0) { // do the following only if they are
                                          // allowed to change
                            rdF[j] -= (sumdF[i] / anzpv[i]);
                        } else { // now those which are not allowed to change
                            rdF[j] = 0.0;
                        }
                    }

        return rdF;
    }

    // main function to do the calculation

    public void ExcuteCalculation() {
        this.log = "";
        int i, j;
        int maxj, Flag;
        double maxl, intersect, med;
        double x0, x1, x2, x3, f1, f2;

        double R = 0.61803399; // golden ratio
        double C = 1.0 - R;
        double h, alpha, sp;

        boolean finish = false;

        double[] a_ps = new double[this.n];
        double aF;
        double[] dF = new double[this.n];
        double[] c_ps = new double[this.n];
        double cF;
        double[] c_dF = new double[this.n];
        double[] b_ps = new double[this.n];
        double bF;
        double[] b_dF = new double[this.n];

        int[] border = new int[this.n];
        int[] plR = new int[this.n];

        checkinput();

        for (i = 0; i < this.n; i++)
            a_ps[i] = this.p[i]; // start initialization

        for (i = 0; i < this.maxiter; i++) {
            this.log += "\n\ndo main iteration step no.:" + i;

            this.log += "\na_ps= (";
            for (j = 0; j < this.n; j++)
                this.log += a_ps[j] + " ";
            this.log += ")";

            aF = FUNC(a_ps); // calculate the function value

            this.log += "\naF= " + aF;

            dF = dFUNCdps(a_ps); // calculate the gradient

            this.log += "\ndF = (";
            for (j = 0; j < this.n; j++)
                this.log += dF[j] + " ";
            this.log += ")";

            // 1) Projection on constrain hyperspace

            b_dF = just_keep_allnorm(dF);

            this.log += "\nb_dF= (";
            for (j = 0; j < this.n; j++)
                this.log += b_dF[j] + " ";
            this.log += ")";

            // 2) test if a_ps is on the border

            for (j = 0; j < this.n; j++) { // where is a_ps on the border?
                if (a_ps[j] - this.pm[j] <= 0.0)
                    border[j] = 1; // here 1 if it is on the border
                else
                    border[j] = 0; // here 0 if it is not on the border
            }

            // 3) if border than plR -> 0

            for (j = 0; j < this.n; j++) { // where points -b_dF outward and
                                           // a_ps
                                           // is on the border?
                if ((border[j] == 1) && (b_dF[j] > 0.0))
                    plR[j] = 0; // if yes, than set plR to 0
                else
                    plR[j] = 1;
            }

            this.log += "\nplR1= (";
            for (j = 0; j < this.n; j++)
                this.log += plR[j] + " ";
            this.log += ")";

            // 4) if border or pl==0 -> plR ->0 // this are now the directions
            // which must not change -> dF ->0

            for (j = 0; j < this.n; j++)
                if (this.pl[j] == 0)
                    plR[j] = 0;

            this.log += "\nplR2= (";
            for (j = 0; j < this.n; j++)
                this.log += plR[j] + " ";
            this.log += ")";

            // 5) Projektion on constrain and active border and loced directions

            dF = keep_allnorm(dF, plR);

            this.log += "\ndF4= (";
            for (j = 0; j < this.n; j++)
                this.log += dF[j] + " ";
            this.log += ")";

            h = 0.0;
            for (j = 0; j < this.n; j++)
                h += dF[j] * dF[j]; // calculates the scalar product from the

            this.log += "\ndF*dF = " + h;

            if (h < this.epsF) {
                this.log += "\n\nStop Iteration because:dF*dF too small!\n";
                finish = true;
                break;
            }

            // now search intersection with borders
            // because sum_i dF[i] = 0.0 there must be an intersection
            maxl = 0.0;
            maxj = -1;
            for (j = 0; j < this.n; j++) {
                if ((dF[j] == 0.0) || (border[j] == 1))
                    continue;
                intersect = dF[j] / (a_ps[j] - this.pm[j]);
                if (intersect > maxl) {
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

                alpha = 1.0 / maxl;
                this.log += "\nalpha=" + alpha;

                for (j = 0; j < this.n; j++)
                    c_ps[j] = a_ps[j] - alpha * dF[j];

                this.log += "\nborder section = c_ps= (";
                for (j = 0; j < this.n; j++) {
                    this.log += c_ps[j] + " ";
                }
                this.log += ")";

                // now check, if minima is bejond the border on the
                // searchedirection

                c_dF = dFUNCdps(c_ps);

                sp = 0.0;

                for (j = 0; j < this.n; j++) {
                    sp += c_dF[j] * dF[j];
                }

                if (sp > 0) {
                    this.log += "\nDo next iteration because minima on search direction is bejond the border.";
                    for (j = 0; j < this.n; j++)
                        a_ps[j] = c_ps[j];
                    continue;
                }
                cF = FUNC(c_ps);
                this.log += "\nF on border = cF=" + cF;

                // bracketing
                med = 0.5; // start in the middle
                for (j = 0; j < this.n; j++)
                    b_ps[j] = a_ps[j] - med * alpha * dF[j];

                bF = FUNC(b_ps);

                if (bF <= cF) {
                    Flag = 0;
                    while (bF > aF) {
                        med *= 0.5;

                        for (j = 0; j < this.n; j++)
                            b_ps[j] = a_ps[j] - med * dF[j] * alpha;

                        bF = FUNC(b_ps);

                        if (med < this.epsL) {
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

                    x0 = 0.0;
                    x1 = med;
                    x2 = med + C * med;
                    x3 = 1.0; // Initialization for the golden ratio search

                } else { // bF > cF
                    Flag = 0;
                    while (bF > cF) {
                        med *= 0.5;

                        for (j = 0; j < this.n; j++)
                            b_ps[j] = c_ps[j] + med * dF[j] * alpha;

                        bF = FUNC(b_ps);

                        if (med < this.epsL) {
                            this.log += "\nSection med is to close to 1!";
                            Flag = 1;
                            break;
                        }
                    }
                    if (Flag == 1) {
                        for (j = 0; j < this.n; j++)
                            a_ps[j] = c_ps[j];
                        this.log += "\nDo next iteration because breacketing reveals minima extrem close to border!";
                        continue;
                    }

                    x0 = 0.0;
                    x1 = 1 - med - C * (1 - med);
                    x2 = 1 - med;
                    x3 = 1.0; // Initialization for the golden ratio search

                }
            }

            // now do the golden ratio search

            for (j = 0; j < this.n; j++)
                c_ps[j] = a_ps[j] - x1 * alpha * dF[j];
            f1 = FUNC(c_ps);

            for (j = 0; j < this.n; j++)
                c_ps[j] = a_ps[j] - x2 * alpha * dF[j];
            f2 = FUNC(c_ps);

            this.log += "\nStart: x1=" + x1 + "  x2=" + x2 + " f1=" + f1 + " f2=" + f2;

            while (Math.abs(x3 - x0) > this.epsG * (Math.abs(x1) + Math.abs(x2))) {
                if (f2 < f1) {
                    x0 = x1;
                    x1 = x2;
                    x2 = R * x1 + C * x3;

                    f1 = f2;
                    for (j = 0; j < this.n; j++)
                        c_ps[j] = a_ps[j] - x2 * alpha * dF[j];
                    f2 = FUNC(c_ps);

                } else {
                    x3 = x2;
                    x2 = x1;
                    x1 = R * x2 + C * x0;
                    f2 = f1;

                    for (j = 0; j < this.n; j++)
                        c_ps[j] = a_ps[j] - x1 * alpha * dF[j];
                    f1 = FUNC(c_ps);
                }
            }
            if (f2 < f1) {
                for (j = 0; j < this.n; j++) {
                    a_ps[j] = a_ps[j] - x2 * alpha * dF[j];
                }
                this.log += "\nEnd: x1=" + x1 + "  x2=" + x2 + " f1=" + f1 + " f2=" + f2;
                this.log += "\nstep=alpha*x2=" + x2 * alpha;
            } else {
                for (j = 0; j < this.n; j++) {
                    a_ps[j] = a_ps[j] - x1 * alpha * dF[j];
                }
                this.log += "\nEnd: x1=" + x1 + "  x2=" + x2 + " f1=" + f1 + " f2=" + f2;
                this.log += "\nstep=alpha*x1=" + x1 * alpha;
            }

            this.log += "\nDo next iteration because minima on current direction was found!";
        }

        if (finish != true) {
            this.log += "Too few Iteration steps!";
        }

        this.log += "\nn= " + this.n + " m= " + this.m + " l= " + this.l + "\nready";

        this.ps = new double[this.n];

        for (i = 0; i < this.n; i++)

            this.ps[i] = a_ps[i];
    }

    // functions to output the result and the log string

    public double[] getPs() {
        return ps;
    }

    public String getLog() {
        return log;
    }

}
