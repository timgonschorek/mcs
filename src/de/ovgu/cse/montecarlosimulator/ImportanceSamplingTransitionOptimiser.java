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
	
	private double[] p;   // vector with all probabilities from the original model
	
	private double[] pm;  // vector with minimal values. The calculation will not
	                      // deliver smaller new values for the ImportanceSampling 
	
	private int[] pl;     // each component of this vector indicates, if the corresponding
	                      // new transition probability can get changed at all.
	                      // pl[i]=0 means ps[i]=p[i]
	                      // pl[i]=1 means ps[i] can get different values than p[i]
	
	private int[] pv;     // all those indices with probabilities from the same
	                      // distribution have the same integer value in this vector
	                      // the numbers starting with 1 up to the numbers of distributions
	                      // must used
	
	
	private int[][] pt;   // table of indices of those probabilities from p[] or ps[],
	                      // which contributed to the total path probability
						  // Index start with 0
	private int m=0;      // number of paths given in the table pt[][], the value gets extracted from pt[][]
	private int l=0;      // general path length(times the number of components in the VECS model),
                          //	the value gets extracted from pt[][]
	     
	
	
	private double[] ps;  // result vector with all probabilities to use later in the MonteCarlo
	                      // Simulation with ImportanceSampling
	
	
	private double eps = 1e-6;  // tiny-Values needed in the algorithm
	private double epsR= 1e-10; 
	private double epsFF= 1e-30;
	private double epsGS= 1e-10;
	
	private int maxiter = 30;    // maximale Anzahl der Iterationen
	
	private String log;          // report from the calculation
	

	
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

	public void setPv(int[] pv) {
		if (pv.length!=this.n) {
			throw new IllegalArgumentException( "Dimension of pv needs to be equal to n" );
		}
		this.pv = pv;
	}

	public void setPt(int[][] pt) {
		int i;
		
		this.m=pt.length;
		this.l=pt[0].length;
		
		for(i=1;i<this.m;i++)
			if ( pt[i].length != this.l)
				throw new IllegalArgumentException( "Length of all paths in pt needs to be the same"); 
		
		this.pt = pt;
	}
	
	
	
	public double getEps() {
		return eps;
	}
	public void setEps(double eps) {
		this.eps = eps;
	}
	public double getEpsR() {
		return epsR;
	}
	public void setEpsR(double epsR) {
		this.epsR = epsR;
	}
	public double getEpsFF() {
		return epsFF;
	}
	public void setEpsFF(double epsFF) {
		this.epsFF = epsFF;
	}
	public double getEpsGS() {
		return epsGS;
	}
	public void setEpsGS(double epsGS) {
		this.epsGS = epsGS;
	}
	public int getMaxiter() {
		return maxiter;
	}
	public void setMaxiter(int maxiter) {
		this.maxiter = maxiter;
	}


	private double FUNK(double[] ps) {	
		double F=0;
		double h;
		int i,j;
		
		for(i=0; i<this.m; i++){  // i goes from 0 to the numer of paths			
			h=1.0;		
			for(j=0;j<this.l;j++) {  //j goes from 0 to the length of paths minus one ( times the number of componets in des VECS-model)
				h*=this.p[this.pt[i][j]]*this.p[this.pt[i][j]]/ps[this.pt[i][j]];
			}		
			F+=h;			
		}		
		return F;
	}
	
	private double[] dFUNKdps(double[] ps) {
		double[] dF = new double[this.n];	
		double[] S = new double[this.m];
		double[][] r = new double[this.m][this.n];	
		double h;
		int i,j,k;		
		// calc S		
		for(i=0;i<this.m;i++){   // i goes from 0 to the numer of paths	
			S[i]=-1.0;
			for(j=0;j<this.l;j++) {  //j goes from 0 to the length of paths minus one ( times the number of componets in des VECS-model)
				S[i]*=this.p[this.pt[i][j]] * this.p[this.pt[i][j]] / (ps[this.pt[i][j]] * ps[this.pt[i][j]]);
			}		
		}			
		// calc r		
		for(i=0;i<this.m;i++) {
			for(j=0;j<this.n;j++) {
				r[i][j]=0.0;
			}
		
			for(j=0;j<this.l;j++) {
	
                h=1.0;
                for(k=0;k<this.l;k++) {
                	if(k!=j) {
                		h*=ps[this.pt[i][k]];
                	}
                }
                r[i][this.pt[i][j]]+=h;
                	
            }             	
		}
		// product from S and r	
		for(k=0;k<this.n;k++) {
			dF[k]=0.0;
			for(i=0;i<this.m;i++)
				dF[k]+=S[i]*r[i][k];
		}		
		return dF;
	}
	
	private double[] keep_allnorm(double[] dF,int[] pl) {
		int i,j;
		int maxpv=0;
		int[] anzpv;
		double[] sumdF;
		double rdF[] = new double[this.n];
		
		for(i=0;i<this.n;i++)
			rdF[i]=dF[i];
		
		for(i=0;i<this.n;i++)
			if(this.pv[i]>maxpv)
				maxpv=this.pv[i];
		
		anzpv = new int[maxpv+1];
		sumdF = new double[maxpv+1];
		for(i=1;i<=maxpv;i++) {
			anzpv[i]=0;
		    sumdF[i]=0.0;
		}
		for(i=0;i<this.n;i++) 
		    if(pl[i]!=0) {
			   anzpv[this.pv[i]]++;
			   sumdF[this.pv[i]]+=dF[i];
		    }
		
		for(i=0;i<this.n;i++) 
			if(anzpv[this.pv[i]]<=1)
				rdF[i]=0.0;
		
		for(i=1;i<=maxpv;i++)    // Durchläuft alle Verbünde
			if(anzpv[i]>1)      // nur die Verbünde mit mehr als 1 Variable, die geändert werden darf
				for(j=0;j<this.n;j++) // Durchläuft alle Übergangswahrscheinlichkeiten
					if(this.pv[j]==i) { // Nur diejenigen des Verbundes, die wir gerade behandeln
						if(pl[j]!=0) { // Nur die, die geändert werden dürfen
							rdF[j]-=(sumdF[i]/anzpv[i]);
						} else { // jetzt die, die nicht geändert werden dürfen	
							rdF[j]=0.0;
						}
				    }
		
		return rdF;
	}
	

	public void ExcuteCalculation() {
		this.log="";
		int i,j;
		int maxj, Flag;
		double maxl, max, med;
		double x0,x1,x2,x3,f1,f2;
		
		double R=0.61803399;             //golden ratio
		double C=1.0-R;
		double h,alpha;
		
		boolean Fertig=false;
		
		double[] a_ps = new double[this.n];
		double aF;
		double[] dF = new double[this.n];
		double[] c_ps = new double[this.n];
		double cF;
		double[] c_dF = new double[this.n];
		double[] b_ps = new double[this.n];
		double bF;
		
		int[] Rand = new int[this.n];
		int[] plR = new int[this.n];
		
		for(i=0;i<this.n;i++)           // start initialization
			   a_ps[i]=this.p[i];
		
		for(i=0;i<this.maxiter;i++) {
			this.log+= "\nStart main Iteration step " + i;
			
			aF=FUNK(a_ps);        // function value
			this.log+= "\naF= "+ aF;
			
			dF=dFUNKdps(a_ps);         // gradient
			
			this.log+="\n"; for(j=0;j<this.n;j++) this.log+=dF[j] + " ";
						
			for(j=0;j<this.n;j++)
				if(this.pl[j]==0)
					dF[j]=0.0;         // set to zero, all values for dimensions which must not change
	
			this.log+="\n"; for(j=0;j<this.n;j++) this.log+=dF[j] + " ";
			
			dF=keep_allnorm(dF,this.pl);
			
			this.log+="\n"; for(j=0;j<this.n;j++) this.log+=dF[j] + " ";
			
			//wo liegt a_ps auf dem Rand?
			for(j=0;j<this.n;j++) {
				if (a_ps[j]-this.pm[j] < this.epsR)
			    	Rand[j]=1;
				else
			        Rand[j]=0;
			}
			
			//wo zeigt -dF nach außen und a_ps liegt auf dem Rand?
			for(j=0;j<this.n;j++) {
				if((Rand[j]==1) &&  (dF[j]>0.0))
					plR[j]=0;
				else	
				    plR[j]=1;
			}
			for(j=0;j<this.n;j++)
				if(plR[j]==0)
					dF[j]=0.0;         // set to zero, all values for dimensions which must not change
	
			for(j=0;j<this.n;j++)
				if(this.pl[j]==0)
					plR[j]=0;         // set to zero, all values for dimensions which must not change
	
			dF=keep_allnorm(dF,plR);
			
			h=0.0;
			for(j=0;j<this.n;j++)
				h+=dF[j]*dF[j];
			this.log+="\nSquare Sum dF = "+h;
			if(h<this.epsFF){
				this.log+="\nSquare Sum dF too small";
				Fertig=true;
				break;
			}
			// Suche Schnitt mit Minimabegrenzungen
			
			max=0.0;
			maxj=0;
			for(j=0;j<this.n;j++) {
				if (dF[j]==0.0) continue;
				if (Rand[j]==1) continue;
				maxl=dF[j]/(a_ps[j] - this.pm[j]);
				if (maxl>max) {
					max=maxl;
					maxj=j;
				}
			}
			if(max==0.0) {
				this.log+="\nno intersection with border";
				Fertig=true;
			    break;
			} 
			
			alpha=1/max;
			
			for(j=0;j<this.n;j++)
				c_ps[j]=a_ps[j]-dF[j]*alpha;
				
			c_dF=dFUNKdps(c_ps);
			for(j=0;j<this.n;j++) {
				if(this.pl[j]==0 || plR[j]==0) {
					plR[j]=0;
					c_dF[j]=0.0;
				}
					
				
				
			c_dF=keep_allnorm(c_dF,plR);
					
			}
			
			if(c_dF[maxj]>0) {
				this.log+="\nDo next iteration because maxima is on the border.";
				for(j=0;j<this.n;j++)
					a_ps[j]=c_ps[j];
                continue;				
			}
			cF=FUNK(c_ps);
			
			med=0.5;
			for(j=0;j<this.n;j++)
			   b_ps[j]=a_ps[j] - med *dF[j]*alpha;
			
			bF=FUNK(b_ps);
			
			if(bF<=cF){
				Flag=0;
				while(bF>aF){
					med*=0.5;
			
					for(j=0;j<this.n;j++)
					   c_ps[j]=b_ps[j];
					for(j=0;j<this.n;j++)
					   b_ps[j]=a_ps[j] - med *dF[j]*alpha;
					
					bF=FUNK(b_ps);
					
					if(med<this.eps){
						this.log+="\nSection med is to close to zero!";
						Flag=1;
						break;
					}
				}
				if (Flag==1){
					Fertig=true;
					break;
				}
				
				x0=0.0; x1=med; x2=med+C*med; x3=1; 
				
			} else {
				Flag=0;
				while(bF>cF){
					med*=0.5;
					
					for(j=0;j<this.n;j++)
					   a_ps[j]=b_ps[j];
					for(j=0;j<this.n;j++)
					   b_ps[j]=c_ps[j] + med *dF[j]*alpha;
					
					bF=FUNK(b_ps);
					
					if(med<this.eps){
						log+="\nSection med is to close to one!";
						Flag=1;
						break;
					}	
				}
				if(Flag==1) {
					for(j=0;j<this.n;j++)
						a_ps[j]=c_ps[j];
					continue;
				}
				
				x0=0.0; x1=1-med-C*(1-med); x2=1-med; x3=1; 
				
			}
			
			// now do the golden ratio search
			
			for(j=0;j<this.n;j++)
				c_ps[j]=a_ps[j]- x1 *alpha*dF[j];
			f1=FUNK(c_ps);
	
			for(j=0;j<this.n;j++)
				c_ps[j]=a_ps[j]- x2 *alpha*dF[j];
			f2=FUNK(c_ps);
	
			
			while(Math.abs(x3-x0)>this.epsGS*(Math.abs(x1)+Math.abs(x2))) {
				if(f2<f1) {
					x0=x1; x1=x2; x2=R*x1+C*x3;
					
				    f1=f2; 
					for(j=0;j<this.n;j++)
						c_ps[j]=a_ps[j]- x2 *alpha*dF[j];
					f2=FUNK(c_ps);
					
				} else {
				    x3=x2; x2=x1; x1=R*x2+C*x0;
				    f2=f1; 
				    
					for(j=0;j<this.n;j++)
						c_ps[j]=a_ps[j]- x1 *alpha*dF[j];
					f1=FUNK(c_ps);	
				}
			}
		    if(f1<f2) {
		    	for(j=0;j<this.n;j++)
		             a_ps[j]=a_ps[j] - x1*alpha*dF[j];
		      } else {
		    	  for(j=0;j<this.n;j++)
		             a_ps[j]=a_ps[j] - x2*alpha*dF[j];
		      }
		}
		
		if (Fertig!=true) {
			this.log+="Too few Iteration steps!";
		}
				
		this.log+= "\nn= " + this.n + " m= " + this.m + " l= " + this.l + "\nready" ;
		
		this.ps = new double[this.n];
		
		for(i=0;i<this.n;i++)
			
		   this.ps[i]=a_ps[i];
	}

	
	
	
	
	public double[] getPs() {
		return ps;
	}

	public String getLog() {
		return log;
	}




}
