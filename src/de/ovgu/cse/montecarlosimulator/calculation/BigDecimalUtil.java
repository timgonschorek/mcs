package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * @see http://blog.udby.com/archives/17
 * @author Jesper Udby
 *
 */
public class BigDecimalUtil {

	private static final BigDecimal TWO = new BigDecimal("2");
	 
	public static BigDecimal sqrt(BigDecimal x, MathContext mc) {
		if(x.equals(BigDecimal.ZERO)) {
			return BigDecimal.ZERO;
		}
		BigDecimal g = x.divide(TWO, mc);
		boolean done = false;
		final int maxIterations = mc.getPrecision() + 1;		
		for (int i = 0; !done && i < maxIterations; i++) {
			// r = (x/g + g) / 2
			BigDecimal r = x.divide(g, mc);
			r = r.add(g);
			r = r.divide(TWO, mc);
			done = r.equals(g);
			g = r;
		}
		return g;
	}
	
	public static int compare(BigDecimal o1, BigDecimal o2) {
		return o1.compareTo(o2);
	}
	
}
