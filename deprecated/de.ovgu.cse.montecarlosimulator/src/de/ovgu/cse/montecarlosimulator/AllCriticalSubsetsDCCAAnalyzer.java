package de.ovgu.cse.montecarlosimulator;

import java.util.BitSet;
import java.util.List;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.analysis.DCCAAnalyzer;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.AbstractSMVAdaptor;

public class AllCriticalSubsetsDCCAAnalyzer extends DCCAAnalyzer {

	public AllCriticalSubsetsDCCAAnalyzer(SamlSystem system, AbstractSMVAdaptor nusmvAdaptor) {
		super(system, nusmvAdaptor);
	}
	
	/**
	 * ignore filtering of critical subsets
	 */
	@Override
	protected boolean isSuperset(BitSet superset, List<BitSet> subset) {
		return false;
	}

}
