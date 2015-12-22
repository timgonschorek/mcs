package de.ovgu.cse.montecarlosimulator.deprecated;

import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;

/**
 * For test purposes, remove, or change to Unit Test
 * @author Ben Rabeler
 */
@Deprecated
public class ISTODemo {

	public static void main(String[] args) {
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
		for (i=0; i<n ; i++) 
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
		
		String log;
				
		
		
		
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		
		ISTO.Init(n);
		
		ISTO.setP(p);
		ISTO.setPv(pv);
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		
		ISTO.setPt(pt);
		ISTO.setMaxiter(22);
		
		ISTO.ExcuteCalculation();
		
		
		ps=ISTO.getPs();
		log=ISTO.getLog();
				
		System.out.println(log);
	
		for(i=0;i<7;i++) {
			for(j=0;j<7;j++)
				System.out.print(Math.round(10000000*(ps[7*i+j]))/10000000.0+" ");
			System.out.print("\n");
		}
		
	}

}