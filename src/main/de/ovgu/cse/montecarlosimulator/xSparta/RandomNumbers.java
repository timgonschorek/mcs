package de.ovgu.cse.montecarlosimulator.xSparta;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

class RandomNumbers
{
	public static void main(String args[]) {
	    List<BigDecimal[]> sampleProbs = new LinkedList<>();
	    sampleProbs = getRandProbs();
	    System.out.println(sampleProbs.get(0).length);
		for (int i = 0 ; i < 1000 ; i++) {
    	  	System.out.println(sampleProbs.get(i)[0]);
      }
	}
  public static List<BigDecimal[]> getRandProbs()
  {
    List<BigDecimal[]> sampleProbs = new LinkedList<>();
    BigDecimal[] tmp = new BigDecimal[24];
    RandomNumbers randomNumbers = new RandomNumbers();
    double divVal = 1000;
  	int[] rand1 = randomNumbers.getUniDistRand(1000);
  	int[] rand2 = randomNumbers.getUniDistRand(1000);
  	int[] rand3 = randomNumbers.getUniDistRand(1000);
  	int[] rand4 = randomNumbers.getUniDistRand(1000);
  	int[] rand5 = randomNumbers.getUniDistRand(1000);
  	int[] rand6 = randomNumbers.getUniDistRand(1000);
  	int[] rand7 = randomNumbers.getUniDistRand(1000);
  	int[] rand8 = randomNumbers.getUniDistRand(1000);
  	int[] rand9 = randomNumbers.getUniDistRand(1000);
  	int[] rand10 = randomNumbers.getUniDistRand(1000);
  	int[] rand11 = randomNumbers.getUniDistRand(1000);
  	int[] rand12 = randomNumbers.getUniDistRand(1000);
  	
  	for(int i=0 ; i<1000 ; i++) {
      	tmp = new BigDecimal[24];
      	tmp[0] = new BigDecimal((rand1[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[1] = new BigDecimal((1-rand1[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[2] = new BigDecimal((rand2[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[3] = new BigDecimal((1-rand2[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[4] = new BigDecimal((rand3[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[5] = new BigDecimal((1-rand3[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[6] = new BigDecimal((rand4[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[7] = new BigDecimal((1-rand4[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[8] = new BigDecimal((rand5[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[9] = new BigDecimal((1-rand5[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[10] = new BigDecimal((rand6[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[11] = new BigDecimal((1-rand6[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[12] = new BigDecimal((rand7[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[13] = new BigDecimal((1-rand7[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[14] = new BigDecimal((rand8[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[15] = new BigDecimal((1-rand8[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[16] = new BigDecimal((rand9[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[17] = new BigDecimal((1-rand9[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[18] = new BigDecimal((rand10[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[19] = new BigDecimal((1-rand10[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[20] = new BigDecimal((rand11[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[21] = new BigDecimal((1-rand11[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	tmp[22] = new BigDecimal((rand12[i]/divVal)).round(MathContext.DECIMAL64);
      	tmp[23] = new BigDecimal((1-rand12[i]/divVal)).round(MathContext.DECIMAL64);
      	
      	
      	sampleProbs.add(tmp.clone());
      }
	return sampleProbs;
  }
  
  public int[] getUniDistRand(int n) {
	  int[] solutionArray = new int[n];
		for(int i=0 ; i<n ; i++) {
			solutionArray[i]=i+1;
		}
		shuffleArray(solutionArray);
	return solutionArray;
  }
  
  // Implementing Fisher–Yates shuffle
  static void shuffleArray(int[] ar)
  {
    Random rnd = ThreadLocalRandom.current();
    for (int i = ar.length - 1; i > 0; i--)
    {
      int index = rnd.nextInt(i + 1);
      int a = ar[index];
      ar[index] = ar[i];
      ar[i] = a;
    }
  }
}