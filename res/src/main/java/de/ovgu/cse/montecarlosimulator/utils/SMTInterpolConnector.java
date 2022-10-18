package de.ovgu.cse.montecarlosimulator.utils;

import de.ovgu.cse.vecs.saml.ISamlNode;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.*;
import de.ovgu.cse.vecs.saml.saml.impl.*;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.uni_freiburg.informatik.ultimate.logic.*;
import de.uni_freiburg.informatik.ultimate.smtinterpol.smtlib2.SMTInterpol;
import org.eclipse.xtext.EcoreUtil2;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

import static de.ovgu.cse.montecarlosimulator.utils.CartesianProduct.makeCartesianProduct;

public class SMTInterpolConnector {
    private Script m_script;
    private LinkedList<Declaration> m_requiredStateVars;
    private LinkedList<String> m_alreadyDeclared;
    private LinkedList<String> m_alreadyDeclaredDash;
    private Map<ProbabilisticAssignment, Integer> m_probID;
    private int m_trID = 0;
    private int m_ndID = 0;
    private int m_dummyProbID = 0;
    private boolean m_alreadyInit = false;
    private StringBuilder m_smtProg = new StringBuilder();
    private boolean m_COMP_KEY = false;
    public SMTInterpolConnector(SamlSystem samlSystem, ProbabilisticAssignment[] probID){
        m_script = new SMTInterpol();


        m_script.setOption(":interactive-mode", true);
        m_script.setOption(":produce-assignments", true);
        m_script.setOption(":verbosity", 0);

        m_probID = new HashMap<>();
        m_alreadyDeclared = new LinkedList<>();
        m_alreadyDeclaredDash = new LinkedList<>();
        //we have to look the stuff up so change from an array into a hash map
        for(int i=0; i<probID.length; i++){
            m_probID.put(probID[i], Integer.valueOf(i));
        }

        m_script.setLogic(Logics.QF_UFLIRA);
        m_requiredStateVars = new LinkedList<Declaration>();

        init(samlSystem, this.m_script);
    }


    private HashMap<String, Integer> getState(HashMap<String, HashMap<Integer, String>> _ce, int _step){
        HashMap<String, Integer> ret = new HashMap<>();

        for (Map.Entry<String, HashMap<Integer, String>> it : _ce.entrySet()){
            ret.put(it.getKey(), Integer.valueOf(it.getValue().get(_step)));
        }
        return ret;
    }

    /**
     *
     * @param _ce
     * @return
     */

    public HashMap<HashMap<String, Integer>, ArrayList<ArrayList<Integer>>> retrieveNondets(HashMap<String, HashMap<Integer, String>> _ce) {

        HashMap<HashMap<String, Integer>, ArrayList<ArrayList<Integer>>> actionMap = new HashMap<>();
        int[] probs = new int[m_probID.size()];
        int k = 0;
        int pathLength = _ce.values().iterator().next().size();
        HashMap<String, Integer> lastState = new HashMap<>(), curState = new HashMap<>();
        lastState = getState(_ce, k++);


        while (k < pathLength) {
            this.m_script.push(1);

            addState(lastState, false, this.m_script);

            actionMap.putIfAbsent(lastState, new ArrayList<ArrayList<Integer>>());

            curState = getState(_ce, k++);
            addState(curState, true, this.m_script);

            this.m_script.checkSat();
            ArrayList<Integer> actionsForThisStep = new ArrayList<>();
            ArrayList<String> trueAssignments = new ArrayList<>();
            this.m_script.getAssignment().getTrueAssignments().forEach(a -> trueAssignments.add(a));
            for (String a : this.m_script.getAssignment().getTrueAssignments()) {
                if (a.contains("nd_")){//is a nondet assignment
                    if(trueAssignments.contains(a.substring(0,a.indexOf("nd_")))){ //a belongs to a component that has nondet in this step
                        actionsForThisStep.add(Integer.parseInt(a.substring(a.indexOf("nd_")+3)));
                    }
                }
            }
            if (!actionsForThisStep.isEmpty()) {
                actionMap.get(lastState).add(actionsForThisStep);
            }
            lastState = curState;

            this.m_script.pop(1);
            this.m_alreadyDeclaredDash.clear();
        }
        LinkedList<Integer> ret = new LinkedList<>();
        for (int i = 0; i < probs.length; i++){
            ret.add(Integer.valueOf(probs[i]));
        }
        actionMap.values().removeIf(List::isEmpty);
        return actionMap;
    }

    //TODO: fix bugs with this
    public ArrayList<ArrayList<Integer>> retrieveNondetActionsForState(HashMap<String, Integer> state_) {
    	
    	//c_ is for condition not component
        ArrayList<ArrayList<Integer>> actionMap = new ArrayList<>();
        int[] probs = new int[m_probID.size()];
        int k = 0;

        this.m_script.push(1); ///??????

        addState(state_, false, this.m_script);

        ArrayList<String> allNdets = new ArrayList<>();
        HashMap<Integer,ArrayList<String>> ndetsForThisStep = new HashMap<>();

        this.m_script.checkSat();
        ArrayList<Integer> actionsForThisStep = new ArrayList<>();
        ArrayList<String> trueAssignments = new ArrayList<>();
        this.m_script.getAssignment().getTrueAssignments().forEach(a -> trueAssignments.add(a));

        //grab ALL nondets in model
        for (String a : this.m_script.getAssignment().getFalseAssignments()){
            if (a.contains("nd_")){
                allNdets.add(a);
            }
        }
        for (String a : this.m_script.getAssignment().getTrueAssignments()) {
            if (a.contains("nd_")){
                allNdets.add(a);
            }
        }

        //filter out all component numbers that are relevant for the nondets of the state
        ArrayList<Integer> usedComps = new ArrayList<Integer>();
        //(ArrayList<Integer>) trueAssignments.stream().filter(s -> s.contains("nd_") && trueAssignments.contains(s.substring(0, s.indexOf("nd_")))).map(s -> Integer.parseInt(s.substring(s.indexOf("c_") +2, s.indexOf("nd_")))).collect(Collectors.toList());
        for (String a : allNdets) {
        	
        	if (trueAssignments.contains(a.substring(0, a.indexOf("nd_")))){
        		//System.out.println("assignment: " + a);
        		//System.out.println(a.indexOf("c_")+2 + " to " + a.indexOf("nd_"));
        		String compS= a.substring(a.indexOf("c_")+2, a.indexOf("nd_"));
        		//System.out.println("extracted component: " + compS);
        		usedComps.add(Integer.parseInt(compS));
        	}
        }
        if (!usedComps.isEmpty()) {
            ArrayList<ArrayList<Integer>> ndetsPerComp = new ArrayList<>();
            for (int comp : usedComps) {
                ArrayList ndets = new ArrayList();
                for (String a : allNdets) {
                    if (a.contains("c_"+comp)) { //if nondets for the state match a used component, add them to componentwise lists
                        ndets.add(Integer.parseInt(a.substring(a.indexOf("nd_") + 3)));
                    }
                }
                if (!ndets.isEmpty()) {
                    ndetsPerComp.add(ndets);
                }
            }
            //System.out.println("ndets per comp: " + ndetsPerComp);

           actionMap = makeCartesianProduct(ndetsPerComp);

        } //else {
//        	System.out.println("Empty comps for state " + state_ + " with true ndets " + trueAssignments.stream().filter((s) -> {return s.contains("nd_");}).collect(Collectors.toList()));
//        }
        this.m_script.pop(1);
        this.m_alreadyDeclaredDash.clear();

        return actionMap;
    }

    public List<Integer> retrieveProbAssignments(HashMap<String, HashMap<Integer, String>> _ce) {
        int[] probs = new int[m_probID.size()];
        int k = 0;
        int pathLength = _ce.values().iterator().next().size();
        HashMap<String, Integer> lastState = new HashMap<>(), curState = new HashMap<>();
        lastState = getState(_ce, k++);


        while (k < pathLength) {
            this.m_script.push(1);

            addState(lastState, false, this.m_script);
            curState = getState(_ce, k++);
            addState(curState, true, this.m_script);
            lastState = curState;

            this.m_script.checkSat();

            List<String> trueAssignments = new LinkedList<>();
            this.m_script.getAssignment().getTrueAssignments().forEach(a -> trueAssignments.add(a));

            for (String a : this.m_script.getAssignment().getTrueAssignments()) {
                if (a.contains("p_")){//is a probabilistic assignment
                    if(trueAssignments.contains(a.substring(0,a.indexOf("p_")))){
                        probs[Integer.parseInt(a.substring(a.indexOf("p_")+2))] = probs[Integer.parseInt(a.substring(a.indexOf("p_")+2))] + 1;
                    }
                }
            }
            this.m_script.pop(1);
            this.m_alreadyDeclaredDash.clear();
        }
        LinkedList<Integer> ret = new LinkedList<>();
        for (int i = 0; i < probs.length; i++){
            ret.add(Integer.valueOf(probs[i]));
        }
        return ret;
    }

    public List<Integer> retrieveProbAssignments(NuSMVCounterExample ce) {
        int[] probs = new int[m_probID.size()];
        SimulatorHistoryState state = ce.getHistory().getCurrentState();
        int k = 0;
        while (state.getPreviousState() != null) {
            this.m_script.push(1);

            addState(state, true, this.m_script);
            state = state.getPreviousState();
            addState(state, false, this.m_script);
            this.m_script.checkSat();

            List<String> trueAssignments = new LinkedList<>();
            this.m_script.getAssignment().getTrueAssignments().forEach(a -> trueAssignments.add(a));

//            System.out.println("Valid Prob Ass:");
            for (String a : this.m_script.getAssignment().getTrueAssignments()) {
                if (a.contains("p_")){//is a probabilistic assignment
//                    System.out.println(a.substring(0,a.indexOf("p_")));
//                    System.out.println(a.substring(a.indexOf("p_")));
                    if(trueAssignments.contains(a.substring(0,a.indexOf("p_")))){
//                        System.out.print(a + ", ");
                        probs[Integer.parseInt(a.substring(a.indexOf("p_")+2))] = probs[Integer.parseInt(a.substring(a.indexOf("p_")+2))] + 1;
                    }
                }
            }
//            System.out.println("\n");
            this.m_script.pop(1);
            this.m_alreadyDeclaredDash.clear();
        }

//        System.out.println("ProbArray: ");
        LinkedList<Integer> ret = new LinkedList<>();
        for (int i = 0; i < probs.length; i++){
            ret.add(Integer.valueOf(probs[i]));
//            System.out.print(probs[i] + " , ");
        }
//        System.out.println();
        return ret;
    }

    private void  addState(HashMap<String, Integer> _state, boolean _nextState, Script _s){
        String sfx = "";
        if (_nextState) {
            sfx = "_dash";
//            System.out.println("Next State: ");
        }else{
//            System.out.println("current state: ");
        }
//        StringBuffer varName = new StringBuffer();
//        StringBuffer val = new StringBuffer();
//        StringBuffer out = new StringBuffer();
        for(Map.Entry<String, Integer> valuation : _state.entrySet()){
            String fqn = valuation.getKey() + sfx;
            //resolve discrepancy in fqn!!! TODO: define clean name spacing resolution

            if (fqn.contains("fmObs") || fqn.contains("__P_STATE__") || fqn.contains("__INITCOMP__") || fqn.contains("__P_PROB_UPDATE__")) {
                continue;
            }

            fqn = fqn.replace("__COMP__", ".");
            try {
//                System.out.println(fqn);

                _s.assertTerm(_s.term("=", _s.term(fqn), _s.numeral(new BigInteger(valuation.getValue().toString()))));
            } catch (SMTLIBException e){
                e.printStackTrace();
            }
            //            varName.append(fqn).append("\t").append(", ");
//            val.append(new BigInteger(valuation.getValue().toString())).append("\t").append(", ");
        }
//        out.append(varName).append("\n");
//        out.append(val).append("\n");
//        System.out.println(out);
    }

    private void  addState(SimulatorHistoryState state, boolean nextState, Script s){
        String sfx = "";
        if (nextState) {
            sfx = "_dash";
            //           System.out.println("Next State: ");
        }else{
            //           System.out.println("current state: ");
        }
        StringBuffer varName = new StringBuffer();
        StringBuffer val = new StringBuffer();
        StringBuffer out = new StringBuffer();
        for(Map.Entry<Declaration, BigDecimal> valuation : state.getNumericStateValues().entrySet()){
            String fqn = getCleanFqn(valuation.getKey()) + sfx;//SamlAstHelper.getFQN(valuation.getKey()) + sfx;

            if (fqn.contains("fmObs")) {
                continue;
            }
            if(!this.m_alreadyDeclaredDash.contains(fqn)) {
                s.declareFun(fqn, new Sort[0], s.sort("Int"));
                this.m_alreadyDeclaredDash.add(fqn);
            }
            s.assertTerm(s.term("=", s.term(fqn), s.numeral(valuation.getValue().toBigInteger())));
            varName.append(fqn).append("\t").append(", ");
            val.append(valuation.getValue().toBigInteger()).append("\t").append(", ");
        }
        out.append(varName).append("\n");
        out.append(val).append("\n");
        //System.out.println(out);

    }
    private String getCleanFqn(Variable decl){
        return SamlAstHelper.getFQN(decl).replace("__COMP__", ".");
    }


    private void init(SamlSystem system, Script s){
        List<Term> tmpUpd = new LinkedList<>();
        for (Component c : EcoreUtil2.getAllContentsOfType(system.getAst(), Component.class)) {
            for (Update u : EcoreUtil2.getAllContentsOfType(c, Update.class)) {
                tmpUpd.add(addToScript(u, s));
            }
            if (tmpUpd.size() <= 1){
                s.assertTerm(tmpUpd.get(0));
            }else{
                s.assertTerm(s.term("or", tmpUpd.toArray(new Term[tmpUpd.size()])));
            }
            tmpUpd.clear();
        }
        this.m_alreadyInit = true;
    }


    private Term addToScript(Update src, Script s) {
        Annotation a = new Annotation(":named", "c_" + ++this.m_trID);
        Term condition = addToScript(src.getCondition(), s);
        condition = s.annotate(condition, a);
        Term ass = addToScript(src.getAssignments(), s);
        try {
            return s.term("and", condition, ass);
        } catch(Exception e){
            System.err.println(e.getMessage());
        }
        return null;
    }

    boolean multiNondet = false;
    private Term addToScript(NondeterministicAssignments src, Script s) {
        List<Term> disj = new LinkedList<>();
        if(src.getNondeterministicAssignment().size() > 1){
            multiNondet = true;
        }
        for(NondeterministicAssignment nondetAss : src.getNondeterministicAssignment()) {
            disj.add(addToScript(nondetAss, s));
        }

        multiNondet = false;

        if (disj.size() > 1)
            return s.term("or", disj.toArray(new Term[disj.size()]));
        else
            return disj.get(0);

    }


    private Term addToScript(IgnorableNode src, Script s){
        if (src instanceof NondeterministicAssignments) {
            return addToScript((NondeterministicAssignments) src, s);
        }
        if (src instanceof NondeterministicAssignment) {
            return addToScript((NondeterministicAssignment) src, s);
        }
        if (src instanceof ProbabilisticAssignments) {
            return addToScript((ProbabilisticAssignments) src, s);
        }
        if (src instanceof ProbabilisticAssignment) {
            return addToScript((ProbabilisticAssignment) src, s);
        }
        if (src instanceof NextStateAssignments) {
            return addToScript((NextStateAssignments) src, s);
        }
        if (src instanceof NextStateAssignment) {
            return addToScript((NextStateAssignment) src, s);
        }
        return null;
    }

    private Term addToScript(NondeterministicAssignment src, Script s) {
        if(src.isIgnored()) {
            IgnorableNode tmp = src;
            while(tmp.isIgnored()) {
                tmp = (IgnorableNode) tmp.getRelayTarget();
            }
            if(multiNondet) {
                Annotation a = new Annotation(":named", "c_" + this.m_trID + "nd_" + m_ndID++);
                return m_script.annotate(addToScript(tmp, s), a);
            }
            else{
                return addToScript(tmp, s);
            }
        }
        if(multiNondet) {
            Annotation a = new Annotation(":named", "c_" + this.m_trID + "nd_" + m_ndID++);
            return m_script.annotate(addToScript(src.getProbabilisticAssignments(), s), a);
        }
        else{
            return addToScript(src.getProbabilisticAssignments(), s);
        }
    }


    private Term addToScript(ProbabilisticAssignments src, Script s) {
        List<Term> disj = new LinkedList<>();
        for(ProbabilisticAssignment probAss : src.getProbabilisticAssignment()) {
            disj.add(addToScript(probAss, s));
        }
        if (disj.size() > 1)
            return s.term("or", disj.toArray(new Term[disj.size()]));
        else
            return disj.get(0);
    }


    private Term addToScript(ProbabilisticAssignment src, Script s) {
        if(src.isIgnored()) {
            IgnorableNode tmp = src;
            while(tmp.isIgnored()) {
                tmp = (IgnorableNode) tmp.getRelayTarget();
            }
            return addToScript(tmp, s);
        }

        Term nextAss = addToScript(src.getNextStateAssignments(), s);
        Annotation a;
        if(src.getProbability() != null && (ValueParseHelper.getNumericValue(src.getProbability()).compareTo(BigDecimal.ONE) <0)
                && (ValueParseHelper.getNumericValue(src.getProbability()).compareTo(BigDecimal.ZERO) > 0)){   // probability available
            a = new Annotation(":named", "c_" + this.m_trID + "p_" + m_probID.get(src).toString());
        }else{
            a = new Annotation(":named", "c_" + this.m_trID + "p_" + Integer.toString(m_dummyProbID++));
        }
        nextAss = s.annotate(nextAss, a);
        return nextAss;
    }


    private Term addToScript(NextStateAssignments src, Script s) {
        if(src.isIgnored()) {
            IgnorableNode tmp = src;
            while(tmp.isIgnored()) {
                tmp = (IgnorableNode) tmp.getRelayTarget();
            }
        }

        List<Term> conj = new LinkedList<>();
        for(NextStateAssignment nextStateAss : src.getNextStateAssignment()) {
            conj.add(addToScript(nextStateAss, s));
        }

        if(conj.size() <= 1)
            return conj.get(0);
        else
            return s.term("and", conj.toArray(new Term[conj.size()]));
    }


    private Term addToScript(NextStateAssignment src, Script s) {
        if(src.isIgnored()) {
            IgnorableNode tmp = src;
            while(tmp.isIgnored()) {
                tmp = (IgnorableNode) tmp.getRelayTarget();
            }
            return addToScript(tmp, s);
        }
        Term test = addToScript(src.getValue(), s);
        Term newS = addToScript(src.getNewState(), s);
        return s.term("=", addToScript(src.getNewState(), s), addToScript(src.getValue(), s));
    }


    private Term addToScript(NewState src, Script s) {
        m_requiredStateVars.add(src.getRef());
        String suffix = "_dash";
        // String fqn = SamlAstHelper.getFQN(src.getRef());
        String fqn = getCleanFqn(src.getRef());//SamlAstHelper.getFQN(src.getRef());
        if(!this.m_alreadyDeclared.contains(fqn)) {
            s.declareFun(fqn, new Sort[0], s.sort("Int"));
            this.m_alreadyDeclared.add(fqn);
        }

        fqn = fqn + suffix;
        if(!this.m_alreadyDeclared.contains(fqn)) {
            s.declareFun(fqn, new Sort[0], s.sort("Int"));
            this.m_alreadyDeclared.add(fqn);
        }


        return s.term(fqn);
    }

    private Term addToScript(Expression src, Script s) {
        if( src instanceof BoolLiteral ){
            return addToScript((BoolLiteralImpl)src, s);
        }

        if( src instanceof NumberLiteral ){
            return addToScript((NumberLiteralImpl)src, s);
        }

        if( src instanceof VariableQualifier ){
            return addToScript((VariableQualifierImpl)src, s);
        }

        if( src instanceof UnaryMinus ){
            return addToScript((UnaryMinusImpl)src, s);
        }

        if( src instanceof Plus ){
            return addToScript((PlusImpl)src, s);
        }

        if( src instanceof Minus ){
            return addToScript((MinusImpl)src, s);
        }

        if( src instanceof Multi ){
            return addToScript((MultiImpl)src, s);
        }

        if( src instanceof Div ){
            return addToScript((DivImpl)src, s);
        }

        if( src instanceof MinMaxMax ){
            return addToScript((MinMaxMaxImpl)src, s);
        }

        if( src instanceof MinMaxMin ){
            return addToScript((MinMaxMinImpl)src, s);
        }

        if( src instanceof Comparison ){
            return addToScript((ComparisonImpl)src, s);
        }

        if( src instanceof Next ){
            return addToScript((NextImpl)src, s);
        }

        if( src instanceof Globally ){
            return addToScript((GloballyImpl)src, s);
        }

        if( src instanceof BoundedGlobally ){
            return addToScript((BoundedGloballyImpl)src, s);
        }

        if( src instanceof Finally ){
            return addToScript((FinallyImpl)src, s);
        }

        if( src instanceof BoundedFinally ){
            return addToScript((BoundedFinallyImpl)src, s);
        }

        if( src instanceof PathUntil ){
            return addToScript((PathUntilImpl)src, s);
        }

        if( src instanceof BoundedUntil ){
            return addToScript((BoundedUntilImpl)src, s);
        }

        if( src instanceof AllNext ){
            return addToScript((AllNextImpl)src, s);
        }

        if( src instanceof ExistsNext ){
            return addToScript((ExistsNextImpl)src, s);
        }

        if( src instanceof AllGlobally ){
            return addToScript((AllGloballyImpl)src, s);
        }

        if( src instanceof ExistsGlobally ){
            return addToScript((ExistsGloballyImpl)src, s);
        }

        if( src instanceof AllFinally ){
            return addToScript((AllFinallyImpl)src, s);
        }

        if( src instanceof ExistsFinally ){
            return addToScript((ExistsFinallyImpl)src, s);
        }

        if( src instanceof AllUntil ){
            return addToScript((AllUntilImpl)src, s);
        }

        if( src instanceof ExistsUntilImpl ){
            return addToScript((ExistsUntilImpl)src, s);
        }

        if( src instanceof Not ){
            return addToScript((NotImpl)src, s);
        }

        if( src instanceof And ){
            return addToScript((AndImpl)src, s);
        }

        if( src instanceof Or ){
            return addToScript((OrImpl)src, s);
        }

        if( src instanceof Implication ){
            return addToScript((ImplicationImpl)src, s);
        }

        if( src instanceof IfThenElse ){
            return addToScript((IfThenElseImpl)src, s);
        }
        return null;
    }


    private Term addToScript(IfThenElse src, Script s) {
        return s.term("and", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(Implication src, Script s) {
        return s.term("=>", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(Or src, Script s) {
        return s.term("or", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(And src, Script s) {
        return s.term("and", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(Not src, Script s) {
        return s.term("not", addToScript(src.getExpr(), s));
    }


    private Term addToScript(AllGlobally src, Script script) {
        throw new UnsupportedOperationException();
    }

    private Term addToScript(ExistsGlobally src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(AllFinally src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(ExistsFinally src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(AllNext src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(ExistsNext src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(AllUntil src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(ExistsUntil src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(BoundedUntil src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(PathUntil src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(BoundedFinally src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(Finally src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(BoundedGlobally src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(Globally src, Script script) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(Next src, Script script) {
        throw new UnsupportedOperationException();
    }

    private Term addToScript(Comparison src, Script s) {
        try {
            if(src.getRelation().getLiteral().equals("!=")) {
                return s.term("not",s.term("=", addToScript(src.getLeft(), s), addToScript(src.getRight(), s)));
            }else{
                return s.term(src.getRelation().getLiteral(), addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }


    private Term addToScript(MinMaxMin src, Script s) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(MinMaxMax src, Script s) {
        throw new UnsupportedOperationException();
    }


    private Term addToScript(Plus src, Script s) {
        return s.term("+", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(Minus src, Script s) {
        return s.term("-", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(Multi src, Script s) {
        return s.term("*", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(Div src, Script s) {
        System.err.println("Division in Specification discovered! Please check functionality!!!");
        return s.term("/", addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
    }


    private Term addToScript(UnaryMinus src, Script s) {
        return s.term("-", addToScript(src.getExpr(), s));
    }


    private Term addToScript(VariableQualifier src, Script s){
        Sort sort = s.sort("Int");
        ISamlNode tmpNode = src.getElement().getRef();
        if(tmpNode instanceof Constant) {
            if (((Constant)tmpNode).getDataType() instanceof BoolDataType || ((Constant)tmpNode).getDataType()==null){
                sort = s.sort("Bool");
            }
            if (((Constant)tmpNode).getDataType() instanceof DoubleDataType){
                sort = s.sort("Real");
            }
        }

        if(tmpNode instanceof Formula) {
            if (((Formula)tmpNode).getDataType() instanceof BoolDataType || ((Formula)tmpNode).getDataType()==null){
                sort = s.sort("Bool");
            }
            if (((Formula)tmpNode).getDataType() instanceof DoubleDataType){
                sort = s.sort("Real");
            }
        }
        if(tmpNode instanceof Declaration) {
            m_requiredStateVars.add((Declaration) tmpNode);
        }
        String fqn = getCleanFqn(src.getElement().getRef());//SamlAstHelper.getFQN(src.getElement().getRef());
        if(!this.m_alreadyDeclared.contains(fqn)) {
            s.declareFun(fqn, new Sort[0], sort);
            this.m_alreadyDeclared.add(fqn);
        }
        return s.term(getCleanFqn(src.getElement().getRef()));
    }


    private Term addToScript(NumberLiteral src, Script s) {
        return s.decimal(src.getNumericValue());
    }


    private Term addToScript(BoolLiteral src, Script s) {
        if(src.getBooleanValue()) {
            return s.term("true");
        }else {
            return s.term("false");
        }
    }
}