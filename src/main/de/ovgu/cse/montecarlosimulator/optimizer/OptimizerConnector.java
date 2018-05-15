//package de.ovgu.cse.montecarlosimulator.optimizer;
//
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.LinkedList;
//import java.util.List;
//import java.util.Map;
//
//import com.google.common.collect.Multimap;
//
//import de.ovgu.cse.montecarlosimulator.hazard.HazardRepresentationDecryptor;
//import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
//import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
//import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
//import de.ovgu.cse.vecs.saml.SamlSystem;
//import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
//import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
//import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
//import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
//import de.ovgu.cse.vecs.saml.helper.SamlLogger;
//import de.ovgu.cse.vecs.saml.modification.translation.saml.SamlTranslator;
//import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
//import de.ovgu.cse.vecs.saml.saml.Update;
//import de.ovgu.cse.vecs.saml.simulator.ProbAssignmentCalculator;
//
//
//public class OptimizerConnector {
//	public void startOptimizer() {
//
//		// vector with mini
//		double[] pm = new double[e.p().length];
//		for (mal values. The calculation will not
//		// deliver smaller new values for the ImportanceSampling
//		int i = 0; i < e.p().length; i++) {
//			pm[i] = 0.0000000000001; // airbag
//			// pm[i] = 0.00000001; // elbtunnel
//		}
//
//		// #############################
//		ISTO.Init(e.p().length); // general dimension for the input and
//		// output vectors p, pm, pl, pv and ps
//
//		ISTO.setP(e.p()); // vector with all probabilities from the original model
//		ISTO.setPv(e.pv());
//		ISTO.setPl(e.pl());
//		ISTO.setPm(pm);
//
//		ISTO.setPt(pt);
//		ISTO.setMaxiter(20);
//		ISTO.setepsF(1e-200);
//		ISTO.checkinput();
//		ISTO.ExcuteCalculation();
//
//		SamlLogger.SIMULATOR.info(ISTO.getLog());
//		BigDecimal[] ps = ISTO.getPs();
//
//		SamlLogger.SIMULATOR.info("new p vals");
//		test = "";
//		for (int i = 0; i < ps.length; ++i) {
//			test += ps[i].doubleValue() + ";";
//		}
//		SamlLogger.SIMULATOR.info(test);
//
//		test = "";
//		for (int i = 0; i < pt.size(); i++) {
//			for (int j = 0; j < pt.get(i).size(); j++) {
//				test += ps[pt.get(i).get(j)].doubleValue() + " ";
//			}
//			test += System.lineSeparator();
//		}
//
//		SamlLogger.SIMULATOR.info("####### pt-prob-new-prob ########");
//		SamlLogger.SIMULATOR.info(test);
//		SamlLogger.SIMULATOR.info("###############");
//
//
//		return new OptimizationResult(ps, probAssignToIndex, pt,
//				System.currentTimeMillis() - millis);
//	}
//}