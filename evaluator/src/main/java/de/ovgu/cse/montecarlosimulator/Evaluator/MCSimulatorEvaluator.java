package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.MCSimulator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class MCSimulatorEvaluator {

    public static void main(String[] args) {
//        try {
////            MCSimulator mcs = new MCSimulator("Z:\\tests\\qest_test\\nps\\nps.saml",MCSimulator.SIM_OPT.java, true, true);
////            Timer t = new Timer();
////            List<Integer> samples = Arrays.asList((10000));
////            List<BigDecimal> probs = Arrays.asList(
////                    new BigDecimal("0.999997"),
////                    new BigDecimal("0.000003"),
////                    new BigDecimal("0.487767"),
////                    new BigDecimal("0.512233"),
////                    new BigDecimal("0.475939"),
////                    new BigDecimal("0.524061"),
////                    new BigDecimal("0.475939"),
////                    new BigDecimal("0.524061"),
////                    new BigDecimal("0.446206"),
////                    new BigDecimal("0.553794")
////            );
////
////            List<List<List<SimulationResult>>> ret = mcs.run( probs, 10, 1000000, samples,9, CILevel.one, t,true);
////            System.out.println(ret.get(0).get(0).get(0).getEstimate());
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (SamlException e) {
//            e.printStackTrace();
//        }
    }
}
