   package de.ovgu.cse.montecarlosimulator.tests;

//
// import java.math.BigDecimal;
// import java.util.Arrays;
//
//// import junit.framework.AssertionFailedError;
//
import org.junit.Assert;

// import org.junit.Ignore;
// import org.junit.Test;
//
// import
// de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
//
public class ISTOtest extends Assert {
    //
    // // TODO: fix line 54 (incompatible types: double[] cannot be converted to
    // // java.math.BigDecimal[]) and 65 (double cannot be dereferenced)
    // /*
    // * @Test public void testgradient() { // compare gradient difference
    // * quotient int i, j;
    // *
    // * int n = 49; double[] p_d = { 0, 0.01, 0, 0.99, 0, 0, 0, 0, 0, 0.98, 0,
    // 0,
    // * 0.02, 0, 0, 0, 0, 0.5, 0.5, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0.5, 0.5,
    // 0,
    // * 0, 0, 0, 0.495, 0, 0, 0.495, 0, 0.01, 0, 0, 0, 0, 0, 0, 1 };
    // *
    // * BigDecimal[] p = convertDoubleArray(p_d);
    // *
    // * BigDecimal[] pm = new BigDecimal[n]; for (i = 0; i < n; i++) pm[i] =
    // new
    // * BigDecimal("0.01");
    // *
    // * int[] pl = { 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 1, 1,
    // 0,
    // * 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0,
    // * 0, 0, 0, 0, 0 };
    // *
    // * int[] pv = { 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3,
    // 3,
    // * 3, 4, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 7,
    // * 7, 7, 7, 7, 7 };
    // *
    // * int[][] pt = { { 1, 12, 36, 12, 36, 12, 36, 12, 41 }, // Start with
    // zero
    // * { 1, 12, 36, 12, 36, 12, 41, 48, 48 }, { 1, 12, 36, 12, 41, 48, 48, 48,
    // * 48 }, { 1, 12, 41, 48, 48, 48, 48, 48, 48 } };
    // *
    // * double[] dF; BigDecimal[] Dp, diffQ_dF; BigDecimal h = new
    // * BigDecimal("0.00000001");
    // *
    // * ImportanceSamplingTransitionOptimizer ISTO = new
    // * ImportanceSamplingTransitionOptimizer(); ISTO.Init(n); ISTO.setP(p);
    // * ISTO.setPv(pv); ISTO.setPl(pl); ISTO.setPm(pm); // ISTO.setPt(pt);
    // *
    // * // calc gradient dF = ISTO.dFUNCdps(p);
    // *
    // * // calc diff quotient diffQ_dF = new BigDecimal[n]; Dp = new
    // * BigDecimal[n];
    // *
    // * for (i = 0; i < n; i++) { for (j = 0; j < n; j++) Dp[j] = p[j]; Dp[i] =
    // * Dp[i].add(h); diffQ_dF[i] = (new BigDecimal(ISTO.FUNC(Dp)).subtract(new
    // * BigDecimal(ISTO.FUNC(p)))).divide(h); }
    // *
    // * // if the test fails it could caused from the real difference between
    // //
    // * gradient and difference quotient
    // * assertArrayEquals(convertDoubleArray(dF), diffQ_dF); }
    // */
    //
    // public static BigDecimal[] convertDoubleArray(double[] p_d) {
    // return Arrays.stream(p_d)
    // .mapToObj(val -> new BigDecimal(Double.toString(val)))
    // .toArray(size -> new BigDecimal[size]);
    // }
    //
    // @Test
    // public void testWhiteboard() {
    // // compare gradient difference quotient
    // int i, j;
    //
    // int n = 13;
    // double[] p_d = { 0.99, 0.01, 0.02, 0.98, 0.5, 0.5, 1.0, 0.5, 0.5, 0.01,
    // 0.495, 0.495, 1.0 };
    // BigDecimal[] p = convertDoubleArray(p_d);
    //
    // BigDecimal[] pm = new BigDecimal[n];
    // for (i = 0; i < n; i++)
    // pm[i] = new BigDecimal("0.01");
    //
    // int[] pl = { 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 0 };
    //
    // int[] pv = { 1, 1, 2, 2, 3, 3, 4, 5, 5, 6, 6, 6, 7 };
    //
    // int[][] pt = { { 1, 2, 9 } };
    //
    // BigDecimal[] ps;
    //
    // ImportanceSamplingTransitionOptimizer ISTO = new
    // ImportanceSamplingTransitionOptimizer();
    // ISTO.Init(n);
    // ISTO.setP(p);
    // ISTO.setPv(pv);
    // ISTO.setPl(pl);
    // ISTO.setPm(pm);
    // // ISTO.setPt(pt);
    // ISTO.ExcuteCalculation();
    // ps = ISTO.getPs();
    // System.out.println(ps);
    // }
    //
    // @Test
    // public void test1() {
    // // test with pm[i]=0.01
    // int i;
    //
    // int n = 49;
    // double[] p_d = { 0, 0.01, 0, 0.99, 0, 0, 0, 0, 0, 0.98, 0, 0, 0.02, 0, 0,
    // 0,
    // 0, 0.5, 0.5, 0, 0, 0, 0, 0, 1, 0,
    // 0, 0, 0, 0, 0.5, 0.5, 0, 0, 0, 0, 0.495, 0, 0, 0.495, 0, 0.01, 0, 0, 0,
    // 0, 0,
    // 0, 1 };
    //
    // BigDecimal[] p = convertDoubleArray(p_d);
    // BigDecimal[] pm = new BigDecimal[n];
    // for (i = 0; i < n; i++)
    // pm[i] = new BigDecimal("0.01");
    //
    // int[] pl = { 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 1, 1, 0,
    // 0,
    // 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0,
    // 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0 };
    //
    // int[] pv = { 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
    // 3,
    // 4, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5,
    // 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7 };
    //
    // int[][] pt = { { 1, 12, 36, 12, 36, 12, 36, 12, 41 }, // Start with zero
    // { 1, 12, 36, 12, 36, 12, 41, 48, 48 }, { 1, 12, 36, 12, 41, 48, 48, 48,
    // 48 },
    // { 1, 12, 41, 48, 48, 48, 48, 48, 48 } };
    //
    // BigDecimal[] ps;
    //
    // // the following values could be wrong !
    // double[] check_ps_d = { 0.0, 0.99, 0.0, 0.01, 0.0, 0.0, 0.0, 0.0, 0.0,
    // 0.01,
    // 0.0, 0.0, 0.99, 0.0, 0.0, 0.0, 0.0,
    // 0.5, 0.5, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.5,
    // 0.5,
    // 0.0, 0.0, 0.0, 0.0, 0.01,
    // 0.0, 0.0, 0.01, 0.0, 0.98, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0 };
    // BigDecimal[] check_ps = convertDoubleArray(check_ps_d);
    // ImportanceSamplingTransitionOptimizer ISTO = new
    // ImportanceSamplingTransitionOptimizer();
    // ISTO.Init(n);
    // ISTO.setP(p);
    // ISTO.setPv(pv);
    // ISTO.setPl(pl);
    // ISTO.setPm(pm);
    // // ISTO.setPt(pt);
    // ISTO.ExcuteCalculation();
    // ps = ISTO.getPs();
    //
    // assertArrayEquals(check_ps, ps);
    // }
    //
    // @Test
    // public void test2() {
    // // test with pm[i]=0.001
    // int i;
    //
    // int n = 49;
    // double[] p_d = { 0, 0.01, 0, 0.99, 0, 0, 0, 0, 0, 0.98, 0, 0, 0.02, 0, 0,
    // 0,
    // 0, 0.5, 0.5, 0, 0, 0, 0, 0, 1, 0,
    // 0, 0, 0, 0, 0.5, 0.5, 0, 0, 0, 0, 0.495, 0, 0, 0.495, 0, 0.01, 0, 0, 0,
    // 0, 0,
    // 0, 1 };
    //
    // BigDecimal[] p = convertDoubleArray(p_d);
    //
    // BigDecimal[] pm = new BigDecimal[n];
    // for (i = 0; i < n; i++)
    // pm[i] = new BigDecimal("0.001");
    //
    // int[] pl = { 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 1, 1, 0,
    // 0,
    // 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0,
    // 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0 };
    //
    // int[] pv = { 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
    // 3,
    // 4, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5,
    // 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7 };
    //
    // int[][] pt = { { 1, 12, 36, 12, 36, 12, 36, 12, 41 }, // Start with zero
    // { 1, 12, 36, 12, 36, 12, 41, 48, 48 }, { 1, 12, 36, 12, 41, 48, 48, 48,
    // 48 },
    // { 1, 12, 41, 48, 48, 48, 48, 48, 48 } };
    //
    // BigDecimal[] ps;
    //
    // // the following values could be wrong !
    // double[] check_ps_d = { 0.0, 0.999, 0.0, 0.001, 0.0, 0.0, 0.0, 0.0, 0.0,
    // 0.001, 0.0, 0.0, 0.999, 0.0, 0.0, 0.0,
    // 0.0, 0.5, 0.5, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0,
    // 0.5,
    // 0.5, 0.0, 0.0, 0.0, 0.0,
    // 0.0099, 0.0, 0.0, 0.001, 0.0, 0.9891, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0
    // };
    // BigDecimal[] check_ps = convertDoubleArray(check_ps_d);
    // ImportanceSamplingTransitionOptimizer ISTO = new
    // ImportanceSamplingTransitionOptimizer();
    // ISTO.Init(n);
    // ISTO.setP(p);
    // ISTO.setPv(pv);
    // ISTO.setPl(pl);
    // ISTO.setPm(pm);
    // // ISTO.setPt(pt);
    // ISTO.ExcuteCalculation();
    //
    // ps = ISTO.getPs();
    //
    // assertArrayEquals(check_ps, ps);
    // }
    //
    // @Test
    // public void test3() {
    // // test with pm[i]=0.0001
    // int i;
    //
    // int n = 49;
    // double[] p_d = { 0, 0.01, 0, 0.99, 0, 0, 0, 0, 0, 0.98, 0, 0, 0.02, 0, 0,
    // 0,
    // 0, 0.5, 0.5, 0, 0, 0, 0, 0, 1, 0,
    // 0, 0, 0, 0, 0.5, 0.5, 0, 0, 0, 0, 0.495, 0, 0, 0.495, 0, 0.01, 0, 0, 0,
    // 0, 0,
    // 0, 1 };
    // BigDecimal p[] = convertDoubleArray(p_d);
    // BigDecimal[] pm = new BigDecimal[n];
    // for (i = 0; i < n; i++)
    // pm[i] = new BigDecimal("0.0001");
    //
    // int[] pl = { 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 1, 1, 0,
    // 0,
    // 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0,
    // 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0 };
    //
    // int[] pv = { 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
    // 3,
    // 4, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5,
    // 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7 };
    //
    // int[][] pt = { { 1, 12, 36, 12, 36, 12, 36, 12, 41 }, // Start with zero
    // { 1, 12, 36, 12, 36, 12, 41, 48, 48 }, { 1, 12, 36, 12, 41, 48, 48, 48,
    // 48 },
    // { 1, 12, 41, 48, 48, 48, 48, 48, 48 } };
    //
    // BigDecimal[] ps;
    //
    // // the following values could be wrong !
    // double[] check_ps_d = { 0.0, 0.9999, 0.0, 0.0001, 0.0, 0.0, 0.0, 0.0,
    // 0.0,
    // 0.0001, 0.0, 0.0, 0.9999, 0.0, 0.0,
    // 0.0, 0.0, 0.5, 0.5, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0,
    // 0.0,
    // 0.5, 0.5, 0.0, 0.0, 0.0, 0.0,
    // 0.0099, 0.0, 0.0, 0.0001, 0.0, 0.99, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0 };
    // BigDecimal[] check_ps = convertDoubleArray(check_ps_d);
    // ImportanceSamplingTransitionOptimizer ISTO = new
    // ImportanceSamplingTransitionOptimizer();
    // ISTO.Init(n);
    // ISTO.setP(p);
    // ISTO.setPv(pv);
    // ISTO.setPl(pl);
    // ISTO.setPm(pm);
    // // ISTO.setPt(pt);
    //
    // ISTO.ExcuteCalculation();
    //
    // ps = ISTO.getPs();
    //
    // assertArrayEquals(check_ps, ps);
    // }
    //
    // @Test
    // public void test4() {
    // // test with pm[i]=0.001 and permuted distributions
    // int i, j;
    //
    // int n = 7;
    // double[] p_d = { 0, 0.01, 0, 0.99, 0, 0, 0, 0, 0, 0.98, 0, 0, 0.02, 0, 0,
    // 0,
    // 0, 0.5, 0.5, 0, 0, 0, 0, 0, 1, 0,
    // 0, 0, 0, 0, 0.5, 0.5, 0, 0, 0, 0, 0.495, 0, 0, 0.495, 0, 0.01, 0, 0, 0,
    // 0, 0,
    // 0, 1 };
    //
    // BigDecimal[] p = convertDoubleArray(p_d);
    // BigDecimal[] pm = new BigDecimal[n * n];
    // for (i = 0; i < n * n; i++)
    // pm[i] = new BigDecimal("0.001");
    //
    // int[] pl = { 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 1, 1, 0,
    // 0,
    // 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0,
    // 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0 };
    //
    // int[] pv = { 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
    // 3,
    // 4, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5,
    // 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7 };
    //
    // int[][] pt = { { 1, 12, 36, 12, 36, 12, 36, 12, 41 }, // Start with zero
    // { 1, 12, 36, 12, 36, 12, 41, 48, 48 }, { 1, 12, 36, 12, 41, 48, 48, 48,
    // 48 },
    // { 1, 12, 41, 48, 48, 48, 48, 48, 48 } };
    //
    // BigDecimal[] ps;
    //
    // // the following values could be wrong !
    // double[] check_ps_d = { 0.0, 0.999, 0.0, 0.001, 0.0, 0.0, 0.0, 0.0, 0.0,
    // 0.001, 0.0, 0.0, 0.999, 0.0, 0.0, 0.0,
    // 0.0, 0.5, 0.5, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0,
    // 0.5,
    // 0.5, 0.0, 0.0, 0.0, 0.0,
    // 0.0099, 0.0, 0.0, 0.001, 0.0, 0.9891, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0
    // };
    // BigDecimal[] check_ps = convertDoubleArray(check_ps_d);
    // int perm[] = { 5, 2, 0, 3, 1, 4, 6 };
    //
    // BigDecimal[] p_p = new BigDecimal[n * n];
    // for (i = 0; i < n; i++)
    // for (j = 0; j < n; j++)
    // p_p[n * i + j] = p[n * perm[i] + perm[j]];
    //
    // int[] pl_p = new int[n * n];
    // for (i = 0; i < n; i++)
    // for (j = 0; j < n; j++)
    // pl_p[n * i + j] = pl[n * perm[i] + perm[j]];
    //
    // int[] look_p = new int[n * n];
    // for (i = 0; i < n; i++)
    // for (j = 0; j < n; j++)
    // look_p[n * perm[i] + perm[j]] = n * i + j;
    //
    // int[][] pt_p = new int[4][9];
    // for (i = 0; i < 4; i++)
    // for (j = 0; j < 9; j++)
    // pt_p[i][j] = look_p[pt[i][j]];
    //
    // BigDecimal[] check_p = new BigDecimal[n * n];
    // for (i = 0; i < n; i++)
    // for (j = 0; j < n; j++)
    // check_p[n * i + j] = check_ps[n * perm[i] + perm[j]];
    //
    // ImportanceSamplingTransitionOptimizer ISTO = new
    // ImportanceSamplingTransitionOptimizer();
    // ISTO.Init(n * n);
    // ISTO.setP(p_p);
    // ISTO.setPv(pv);
    // ISTO.setPl(pl_p);
    // ISTO.setPm(pm);
    // // ISTO.setPt(pt_p);
    // ISTO.ExcuteCalculation();
    //
    // ps = ISTO.getPs();
    //
    // assertArrayEquals(check_p, ps);
    // }
    //
    // @Test
    // @Ignore
    // public void test5() {
    // // test with bigger model and pm[i]=0.001
    // int i;
    //
    // int n = 64;
    // double[] p_d = { 0, 0.01, 0, 0.99, 0, 0, 0, 0, 0, 0, 0.98, 0, 0, 0.02, 0,
    // 0,
    // 0, 0, 0, 0.5, 0.5, 0, 0, 0, 0, 0,
    // 0, 1, 0, 0, 0, 0, 0, 0, 0.25, 0.25, 0, 0, 0, 0.5, 0, 0.495, 0, 0, 0.495,
    // 0,
    // 0.01, 0, 0, 0, 0, 0, 0, 0,
    // 1, 0, 0, 0, 0, 0.99, 0, 0, 0.01, 0 };
    // BigDecimal[] p = convertDoubleArray(p_d);
    //
    // BigDecimal[] pm = new BigDecimal[n];
    // for (i = 0; i < n; i++)
    // pm[i] = new BigDecimal("0.001");
    //
    // int[] pl = { 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 0, 1,
    // 1,
    // 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
    // 0, 1, 1, 0, 0, 0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
    // 0, 0,
    // 1, 0, 0, 1, 0 };
    //
    // int[] pv = { 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3,
    // 3,
    // 3, 3, 3, 4, 4, 4, 4, 4, 4, 4, 4, 5,
    // 5, 5, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7, 7, 8,
    // 8, 8,
    // 8, 8, 8, 8, 8, };
    //
    // int[][] pt = { { 1, 10, 20, 34, 20, 34, 20, 39, 62 }, // Start with zero
    // { 1, 10, 20, 34, 20, 39, 62, 54, 54 }, { 1, 10, 20, 39, 62, 54, 54, 54,
    // 54 },
    // { 1, 13, 41, 10, 20, 34, 20, 39, 62 }, { 1, 13, 41, 10, 20, 39, 62, 54,
    // 54 },
    // { 1, 13, 41, 13, 41, 10, 20, 39, 62 }, { 1, 13, 41, 13, 41, 13, 41, 13,
    // 46 },
    // { 1, 13, 41, 13, 41, 13, 44, 39, 62 }, { 1, 13, 41, 13, 41, 13, 46, 54,
    // 54 },
    // { 1, 13, 41, 13, 44, 34, 20, 39, 62 }, { 1, 13, 41, 13, 44, 39, 62, 54,
    // 54 },
    // { 1, 13, 41, 13, 46, 54, 54, 54, 54 }, { 1, 13, 44, 34, 20, 34, 20, 39,
    // 62 },
    // { 1, 13, 44, 34, 20, 39, 62, 54, 54 }, { 1, 13, 44, 39, 62, 54, 54, 54,
    // 54 },
    // { 1, 13, 46, 54, 54, 54, 54, 54, 54 } };
    //
    // BigDecimal[] ps;
    //
    // // the following values could be wrong !
    // double[] check_ps_d = { 0.0, 0.999, 0.0, 0.001, 0.0, 0.0, 0.0, 0.0, 0.0,
    // 0.0,
    // 0.9071015, 0.0, 0.0, 0.0928985,
    // 0.0, 0.0, 0.0, 0.0, 0.0, 0.001, 0.999, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0,
    // 0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
    // 0.1225299, 0.001, 0.0, 0.0, 0.0, 0.8764701, 0.0, 0.1057482, 0.0, 0.0,
    // 0.1971842, 0.0, 0.6970676, 0.0,
    // 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.001, 0.0, 0.0,
    // 0.999, 0.0 };
    //
    // ImportanceSamplingTransitionOptimizer ISTO = new
    // ImportanceSamplingTransitionOptimizer();
    // ISTO.Init(n);
    // ISTO.setP(p);
    // ISTO.setPv(pv);
    // ISTO.setPl(pl);
    // ISTO.setPm(pm);
    // // ISTO.setPt(pt);
    // ISTO.ExcuteCalculation();
    //
    // ps = ISTO.getPs();
    // BigDecimal[] check_ps = convertDoubleArray(check_ps_d);
    // assertArrayEquals(check_ps, ps);
    // }
    //
}