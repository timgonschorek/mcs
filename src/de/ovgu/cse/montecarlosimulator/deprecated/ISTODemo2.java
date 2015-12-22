package de.ovgu.cse.montecarlosimulator.deprecated;

import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;

/**
 * For test purposes, remove, or change to Unit Test
 * @author Ben Rabeler
 */
@Deprecated
public class ISTODemo2 {

	public static void main(String[] args) {
		int i,j;
		
		int n=64;
		double[] p = {0, 0.01 , 0   , 0.99, 0    , 0    , 0   , 0  ,
				      0, 0    , 0.98, 0   , 0    , 0.02 , 0   , 0  ,
				      0, 0    , 0   , 0.5 , 0.5  , 0    , 0   , 0  ,
				      0, 0    , 0   , 1   , 0    , 0    , 0   , 0  , 
				      0, 0	  ,	0.25, 0.25 ,0    , 0    , 0   , 0.5,  
				      0, 0.495, 0   , 0   , 0.495, 0    , 0.01, 0  , 
				      0, 0    , 0   , 0   , 0    , 0    , 1   , 0  ,
				      0, 0    , 0   , 0.99  , 0    , 0    , 0.01  , 0  };
		
		double[] pm = new double[n];
		for (i=0;i<n;i++) 
			pm[i]=0.001;
		
		int[] pl = {0, 1, 0, 1, 0, 0, 0, 0,
			        0, 0, 1, 0, 0, 1, 0, 0, 
			        0, 0, 0, 1, 1, 0, 0, 0,
			        0, 0, 0, 0, 0, 0, 0, 0,
			        0, 0, 1, 1,	0, 0, 0, 1, 
			        0, 1, 0, 0, 1, 0, 1, 0,
			        0, 0, 0, 0, 0, 0, 0, 0, 
			        0, 0, 0, 1, 0, 0, 1, 0};
		
		int[] pv = {1, 1, 1, 1, 1, 1, 1, 1, 
				    2, 2, 2, 2, 2, 2, 2, 2, 
				    3, 3, 3, 3, 3, 3, 3, 3,
				    4, 4, 4, 4, 4, 4, 4, 4, 
				    5, 5, 5, 5, 5, 5, 5, 5, 
				    6, 6, 6, 6, 6, 6, 6, 6, 
				    7, 7, 7, 7, 7, 7, 7, 7,
				    8, 8, 8, 8, 8, 8, 8, 8, };
		
		int[][] pt = {{ 1,   10,   20,   34,   20,   34,   20,   39,   62}, //Start with zero
					{ 1,   10,   20,   34,   20,   39,   62,   54,   54},
					{ 1,   10,   20,   39,   62,   54,   54,   54,   54},
					{ 1,   13,   41,   10,   20,   34,   20,   39,   62},
					{ 1,   13,   41,   10,   20,   39,   62,   54,   54},
					{ 1,   13,   41,   13,   41,   10,   20,   39,   62},
					{ 1,   13,   41,   13,   41,   13,   41,   13,   46},
					{ 1,   13,   41,   13,   41,   13,   44,   39,   62},
					{ 1,   13,   41,   13,   41,   13,   46,   54,   54},
					{ 1,   13,   41,   13,   44,   34,   20,   39,   62},
					{ 1,   13,   41,   13,   44,   39,   62,   54,   54},
					{ 1,   13,   41,   13,   46,   54,   54,   54,   54},
					{ 1,   13,   44,   34,   20,   34,   20,   39,   62},
					{ 1,   13,   44,   34,   20,   39,   62,   54,   54},
					{ 1,   13,   44,   39,   62,   54,   54,   54,   54},
					{ 1,   13,   46,   54,   54,   54,   54,   54,   54}};
	
				     
		double[] ps;
		
		String log;
				
		
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		
		ISTO.Init(n);
		
		ISTO.setP(p);
		ISTO.setPv(pv);
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		
		ISTO.setPt(pt);
		
		
		ISTO.ExcuteCalculation();
		
		
		ps=ISTO.getPs();
		log=ISTO.getLog();
				
		System.out.println(log);
	
		for(i=0;i<8;i++) {
			for(j=0;j<8;j++)
				System.out.print(Math.round(10000000*(ps[8*i+j]))/10000000.0+" ");
			System.out.print("\n");
		}
		
	}

}