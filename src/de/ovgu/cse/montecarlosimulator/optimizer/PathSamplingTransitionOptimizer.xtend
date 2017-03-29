package de.ovgu.cse.montecarlosimulator.optimizer

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.ArrayList
import java.util.List

class PathSamplingTransitionOptimizer {
	List<Integer> pl;
	List<Integer> pv
	List<Integer> pt
	List<BigDecimal> pt_per_p_count
	BigDecimal[]  p
	List<BigDecimal> ps = new ArrayList

	def setP(BigDecimal[] decimals) {
		p = decimals
	}

	def setPv(List<Integer> is) {
		this.pv = is
	}

	def setPl(List<Integer> is) {
		this.pl = is
	}

	def setPt(List<Integer> list) {
		this.pt = list
		this.pt_per_p_count = new ArrayList
		for (var i = 0; i < p.size; i++) {
			val currentDistribution = i
			val size = pt.filter[value|value == currentDistribution].size
			pt_per_p_count += new BigDecimal(size)
		}
	}

	def ExcuteCalculation() {
		var number_probabilities = 0
		var current_distribution = 1
		var count_in_distribution = BigDecimal.ZERO
		for (var i = 0; i < pv.size; i++) {
			if (current_distribution == pv.get(i)) {
				count_in_distribution += pt_per_p_count.get(i)
				number_probabilities++
			} else {
				addToPs(i, number_probabilities, count_in_distribution)
				current_distribution++
				number_probabilities = 1
				count_in_distribution = pt_per_p_count.get(i)
			}
		}
		addToPs(pv.size, number_probabilities, count_in_distribution)
	}
	
	protected def void addToPs(int i, int number_probabilities, BigDecimal count_in_distribution) {
		for (var j = i - number_probabilities; j < i; j++) {
			if (count_in_distribution != BigDecimal.ZERO) {
				ps += pt_per_p_count.get(j).divide(count_in_distribution, 3, RoundingMode.HALF_UP)
			} else {
				ps += p.get(j)
			}
		}
	}

	def List<BigDecimal> getPs() {
		ps
	}

}
