package de.ovgu.cse.montecarlosimulator.util;

import java.util.List;

import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;

public class PathHelper {
	public static int getMaximumHazardPath(List<NuSMVCounterExample> counterExample) {
		int max = 0;
		for (NuSMVCounterExample ce : counterExample) {
			int states = ce.getHistory().getKnownStates().size();
			if (states > max) {
				max = states;
			}
		}
		return max - 1;
	}
}
