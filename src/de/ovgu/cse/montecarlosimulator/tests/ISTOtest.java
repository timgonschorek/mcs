package de.ovgu.cse.montecarlosimulator.tests;

import junit.framework.AssertionFailedError;

import org.junit.Assert;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.ImportanceSamplingTransitionOptimiser;

public class ISTOtest  extends Assert{

    @Test
    public void test() {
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
		
		double[] check_ps ={ 0.0, 0.99, 0.0,  0.01, 0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.01, 0.0,  0.0,  0.99, 0.0, 
		                     0.0, 0.0,  0.0,  0.5,  0.5,  0.0,  0.0,
		                     0.0, 0.0,  0.0,  1.0,  0.0,  0.0,  0.0, 
		                     0.0, 0.0,  0.5,  0.5,  0.0,  0.0,  0.0, 
		                     0.0, 0.01, 0.0,  0.0,  0.01, 0.0,  0.98, 
		                     0.0, 0.0,  0.0,  0.0,  0.0,  0.0,  1.0  };
				
		
		
		
		ImportanceSamplingTransitionOptimiser ISTO = new ImportanceSamplingTransitionOptimiser();
		
		ISTO.Init(n);
		
		ISTO.setP(p);
		ISTO.setPm(pm);
		ISTO.setPl(pl);
		ISTO.setPv(pv);
		
		ISTO.setPt(pt);
		
		ISTO.ExcuteCalculation();
		
		ps=ISTO.getPs();
		
		assertArrayEquals(check_ps, ps, 0.00001);
		
    	assert(true);
		
	}

}