package de.ovgu.cse.montecarlosimulator.tests;

//import junit.framework.AssertionFailedError;

import org.junit.Assert;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.ImportanceSamplingTransitionOptimizer;


public class ISTOtest  extends Assert{

    @Test
    public void testgradient() {
    	// compare gradient difference quotient
		int i,j;
		
		int n=49;
		double[] p = {0, 0.01 , 0   , 0.99, 0    , 0    , 0   ,
				      0, 0    , 0.98, 0   , 0    , 0.02 , 0   ,
				      0, 0    , 0   , 0.5 , 0.5  , 0    , 0   ,
				      0, 0    , 0   , 1   , 0    , 0    , 0   , 
				      0, 0	  ,	0.5	, 0.5 ,	0    , 0    , 0   ,  
				      0, 0.495, 0   , 0   , 0.495, 0    , 0.01, 
				      0, 0    , 0   , 0   , 0    , 0    , 1    };
		
		double[] pm = new double[n];
		for (i=0;i<n;i++) 
			pm[i]=0.01;
		
		int[] pl = {0, 1, 0, 1, 0, 0, 0,
			        0, 0, 1, 0, 0, 1, 0,
			        0, 0, 0, 1, 1, 0, 0,
			        0, 0, 0, 0, 0, 0, 0, 
			        0, 0, 1, 1,	0, 0, 0,  
			        0, 1, 0, 0, 1, 0, 1, 
			        0, 0, 0, 0, 0, 0, 0};
		
		int[] pv = {1, 1, 1, 1, 1, 1, 1, 
				    2, 2, 2, 2, 2, 2, 2, 
				    3, 3, 3, 3, 3, 3, 3,
				    4, 4, 4, 4, 4, 4, 4, 
				    5, 5, 5, 5, 5, 5, 5, 
				    6, 6, 6, 6, 6, 6, 6, 
				    7, 7, 7, 7, 7, 7, 7};
		
		int[][] pt = {{ 1, 12, 36, 12, 36, 12, 36, 12, 41}, //Start with zero
				      { 1, 12, 36, 12, 36, 12, 41, 48, 48},
				      { 1, 12, 36, 12, 41, 48, 48, 48, 48},
				      { 1, 12, 41, 48, 48, 48, 48, 48, 48}};
			
		double[] Dp,dF,diffQ_dF;
		double h=0.00000001;
				
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		ISTO.Init(n);
		ISTO.setP(p);
		ISTO.setPv(pv);
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		ISTO.setPt(pt);
		
        // calc gradient
		dF=ISTO.dFUNCdps(p);
		
		// calc diff quotient
		diffQ_dF=new double[n];
		Dp=new double[n];
		
		for(i=0;i<n;i++) {
			for(j=0;j<n;j++)
				Dp[j]=p[j];
			Dp[i]+=h;
			diffQ_dF[i]=(ISTO.FUNC(Dp) - ISTO.FUNC(p) ) / h;		
		}
		
		// if the test fails it could caused from the real difference between gradient and difference quotient
		assertArrayEquals(dF,diffQ_dF, 0.000000001);
	}
	
    @Test
    public void test1() {
    	// test with pm[i]=0.01
		int i;
		
		int n=49;
		double[] p = {0, 0.01 , 0   , 0.99, 0    , 0    , 0   ,
				      0, 0    , 0.98, 0   , 0    , 0.02 , 0   ,
				      0, 0    , 0   , 0.5 , 0.5  , 0    , 0   ,
				      0, 0    , 0   , 1   , 0    , 0    , 0   , 
				      0, 0	  ,	0.5	, 0.5 ,	0    , 0    , 0   ,  
				      0, 0.495, 0   , 0   , 0.495, 0    , 0.01, 
				      0, 0    , 0   , 0   , 0    , 0    , 1    };
		
		double[] pm = new double[n];
		for (i=0;i<n;i++) 
			pm[i]=0.01;
		
		int[] pl = {0, 1, 0, 1, 0, 0, 0,
			        0, 0, 1, 0, 0, 1, 0,
			        0, 0, 0, 1, 1, 0, 0,
			        0, 0, 0, 0, 0, 0, 0, 
			        0, 0, 1, 1,	0, 0, 0,  
			        0, 1, 0, 0, 1, 0, 1, 
			        0, 0, 0, 0, 0, 0, 0};
		
		int[] pv = {1, 1, 1, 1, 1, 1, 1, 
				    2, 2, 2, 2, 2, 2, 2, 
				    3, 3, 3, 3, 3, 3, 3,
				    4, 4, 4, 4, 4, 4, 4, 
				    5, 5, 5, 5, 5, 5, 5, 
				    6, 6, 6, 6, 6, 6, 6, 
				    7, 7, 7, 7, 7, 7, 7};
		
		int[][] pt = {{ 1, 12, 36, 12, 36, 12, 36, 12, 41}, //Start with zero
				      { 1, 12, 36, 12, 36, 12, 41, 48, 48},
				      { 1, 12, 36, 12, 41, 48, 48, 48, 48},
				      { 1, 12, 41, 48, 48, 48, 48, 48, 48}};
				     
		double[] ps;
		
		// the following values could be wrong !
		double[] check_ps ={ 0.0, 0.99, 0.0,  0.01, 0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.01, 0.0,  0.0,  0.99, 0.0, 
		                     0.0, 0.0,  0.0,  0.5,  0.5,  0.0,  0.0,
		                     0.0, 0.0,  0.0,  1.0,  0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.5,  0.5,  0.0,  0.0,  0.0, 
		                     0.0, 0.01, 0.0,  0.0,  0.01, 0.0,  0.98, 
		                     0.0, 0.0,  0.0,  0.0,  0.0,  0.0,  1.0  };
					
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		ISTO.Init(n);
		ISTO.setP(p);
		ISTO.setPv(pv);
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		ISTO.setPt(pt);
		ISTO.ExcuteCalculation();
		ps=ISTO.getPs();
		
		assertArrayEquals(check_ps, ps, 0.00001);
	}

    @Test
    public void test2() {
    	// test with pm[i]=0.001
		int i;
		
		int n=49;
		double[] p = {0, 0.01 , 0   , 0.99, 0    , 0    , 0   ,
				      0, 0    , 0.98, 0   , 0    , 0.02 , 0   ,
				      0, 0    , 0   , 0.5 , 0.5  , 0    , 0   ,
				      0, 0    , 0   , 1   , 0    , 0    , 0   , 
				      0, 0	  ,	0.5	, 0.5 ,	0    , 0    , 0   ,  
				      0, 0.495, 0   , 0   , 0.495, 0    , 0.01, 
				      0, 0    , 0   , 0   , 0    , 0    , 1    };
		
		double[] pm = new double[n];
		for (i=0;i<n;i++) 
			pm[i]=0.001;
		
		int[] pl = {0, 1, 0, 1, 0, 0, 0,
			        0, 0, 1, 0, 0, 1, 0,
			        0, 0, 0, 1, 1, 0, 0,
			        0, 0, 0, 0, 0, 0, 0, 
			        0, 0, 1, 1,	0, 0, 0,  
			        0, 1, 0, 0, 1, 0, 1, 
			        0, 0, 0, 0, 0, 0, 0};
		
		int[] pv = {1, 1, 1, 1, 1, 1, 1, 
				    2, 2, 2, 2, 2, 2, 2, 
				    3, 3, 3, 3, 3, 3, 3,
				    4, 4, 4, 4, 4, 4, 4, 
				    5, 5, 5, 5, 5, 5, 5, 
				    6, 6, 6, 6, 6, 6, 6, 
				    7, 7, 7, 7, 7, 7, 7};
		
		int[][] pt = {{ 1, 12, 36, 12, 36, 12, 36, 12, 41}, //Start with zero
				      { 1, 12, 36, 12, 36, 12, 41, 48, 48},
				      { 1, 12, 36, 12, 41, 48, 48, 48, 48},
				      { 1, 12, 41, 48, 48, 48, 48, 48, 48}};
				     
		double[] ps;
		
		// the following values could be wrong !
		double[] check_ps ={ 0.0, 0.999, 0.0,  0.001, 0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.001, 0.0,  0.0,  0.999, 0.0, 
		                     0.0, 0.0,  0.0,  0.5,  0.5,  0.0,  0.0,
		                     0.0, 0.0,  0.0,  1.0,  0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.5,  0.5,  0.0,  0.0,  0.0, 
		                     0.0, 0.0099, 0.0,  0.0,  0.001, 0.0,  0.9891, 
		                     0.0, 0.0,  0.0,  0.0,  0.0,  0.0,  1.0  };
				
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		ISTO.Init(n);
		ISTO.setP(p);
		ISTO.setPv(pv);
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		ISTO.setPt(pt);
		ISTO.ExcuteCalculation();

		ps=ISTO.getPs();
		
		assertArrayEquals(check_ps, ps, 0.00001);
	}
    
    @Test
    public void test3() {
    	// test with pm[i]=0.0001
		int i;
		
		int n=49;
		double[] p = {0, 0.01 , 0   , 0.99, 0    , 0    , 0   ,
				      0, 0    , 0.98, 0   , 0    , 0.02 , 0   ,
				      0, 0    , 0   , 0.5 , 0.5  , 0    , 0   ,
				      0, 0    , 0   , 1   , 0    , 0    , 0   , 
				      0, 0	  ,	0.5	, 0.5 ,	0    , 0    , 0   ,  
				      0, 0.495, 0   , 0   , 0.495, 0    , 0.01, 
				      0, 0    , 0   , 0   , 0    , 0    , 1    };
		
		double[] pm = new double[n];
		for (i=0;i<n;i++) 
			pm[i]=0.0001;
		
		int[] pl = {0, 1, 0, 1, 0, 0, 0,
			        0, 0, 1, 0, 0, 1, 0,
			        0, 0, 0, 1, 1, 0, 0,
			        0, 0, 0, 0, 0, 0, 0, 
			        0, 0, 1, 1,	0, 0, 0,  
			        0, 1, 0, 0, 1, 0, 1, 
			        0, 0, 0, 0, 0, 0, 0};
		
		int[] pv = {1, 1, 1, 1, 1, 1, 1, 
				    2, 2, 2, 2, 2, 2, 2, 
				    3, 3, 3, 3, 3, 3, 3,
				    4, 4, 4, 4, 4, 4, 4, 
				    5, 5, 5, 5, 5, 5, 5, 
				    6, 6, 6, 6, 6, 6, 6, 
				    7, 7, 7, 7, 7, 7, 7};
		
		int[][] pt = {{ 1, 12, 36, 12, 36, 12, 36, 12, 41}, //Start with zero
				      { 1, 12, 36, 12, 36, 12, 41, 48, 48},
				      { 1, 12, 36, 12, 41, 48, 48, 48, 48},
				      { 1, 12, 41, 48, 48, 48, 48, 48, 48}};
				     
		double[] ps;
		
		// the following values could be wrong !
		double[] check_ps ={ 0.0, 0.9999, 0.0,  0.0001, 0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.0001, 0.0,  0.0,  0.9999, 0.0, 
		                     0.0, 0.0,  0.0,  0.5,  0.5,  0.0,  0.0,
		                     0.0, 0.0,  0.0,  1.0,  0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.5,  0.5,  0.0,  0.0,  0.0, 
		                     0.0, 0.0099, 0.0,  0.0,  0.0001, 0.0,  0.99, 
		                     0.0, 0.0,  0.0,  0.0,  0.0,  0.0,  1.0  };
					
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		ISTO.Init(n);
		ISTO.setP(p);
		ISTO.setPv(pv);
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		ISTO.setPt(pt);

		ISTO.ExcuteCalculation();
		
		ps=ISTO.getPs();
		
		assertArrayEquals(check_ps, ps, 0.00001);
	}
    
}