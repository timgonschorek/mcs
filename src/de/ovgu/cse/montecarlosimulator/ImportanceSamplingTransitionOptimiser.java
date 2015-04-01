package de.ovgu.cse.montecarlosimulator;

/**
 * 
 * this class holds all the variables and methods needed to calculate the 
 * new transition probabilities needed to execute a MonteCarlo simulation with
 * ImportanceSampling 
 * 
 * @author Dirk Schomburg
 *
 */
public class ImportanceSamplingTransitionOptimiser {
	
	private int n=0;	  // general dimension for all input and output vectors 
	
	private double[] p;   // vector with all probabilities from the original modell
	
	private double[] pm;  // vector with minimal values. The calculation will not
	                      // deliver smaller new values for the ImportanceSampling 
	
	private int[] pl;     // each komponent of this vector indicates, if the corresponding
	                      // new transition probability can get changed at all.
	                      // pl[i]=0 means ps[i]=p[i]
	                      // pl[i]=1 means ps[i] can get diffenrent values than p[i]
	
	private int m=0;      // number of pathes given in the table pt[][]
	private int l=0;      // general path length. 
	private int[][] pt;   // table of indices of those probabilities from p[] or ps[],
	                      // which contributed to the total path probability
	
	private double[] ps;  // vector with all probabilities to use in the MonteCarlo
	                      // Simulation with ImportanceSampling
	
	private double eps = 1e-10;  // tiny-Value needed in the algorithm
	
	private char[] log;    // report from the calculation
	

	
	public void Init(int n) {
		this.n=n;
	}
	
	
	
	public void setP(double[] p) {
		if (p.length!=this.n) {
			throw new IllegalArgumentException( "Dimension of p needs to be equal to n" );
		}
		this.p = p;
	}
	public void setPm(double[] pm) {
		if (pm.length!=this.n) {
			throw new IllegalArgumentException( "Dimension of pm needs to be equal to n" );
		}
		this.pm = pm;
	}
	public void setPl(int[] pl) {
		if (pl.length!=this.n) {
			throw new IllegalArgumentException( "Dimension of pl needs to be equal to n" );
		}
		this.pl = pl;
	}
	public void setPt(int[][] pt) {
		
		this.m=pt.length;
		this.l=pt[0].length;
		
		this.pt = pt;
	}
	
	
	
	public double getEps() {
		return eps;
	}
	public void setEps(double eps) {
		this.eps = eps;
	}
	

	
	
	
	
	public void ExcuteCalculation() {
		
	}

	
	
	
	
	public double[] getPs() {
		return ps;
	}

	public char[] getLog() {
		return log;
	}




}
