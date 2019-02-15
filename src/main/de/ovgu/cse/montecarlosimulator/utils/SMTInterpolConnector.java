package de.ovgu.cse.montecarlosimulator.utils;

import com.google.common.collect.Iterables;
import com.google.gson.JsonObject;

import de.ovgu.cse.montecarlosimulator.scheduler.NondeterministicAction;
import de.ovgu.cse.vecs.saml.ISamlNode;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.*;
import de.ovgu.cse.vecs.saml.saml.impl.*;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.uni_freiburg.informatik.ultimate.logic.*;
import de.uni_freiburg.informatik.ultimate.smtinterpol.smtlib2.SMTInterpol;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.EcoreUtil2;

import java.io.FileNotFoundException;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class SMTInterpolConnector {
    private LoggingScript m_script;
    private LinkedList<Declaration> m_requiredStateVars;
    private LinkedList<String> m_alreadyDeclared;
    private LinkedList<String> m_alreadyDeclaredDash;
    private Map<ProbabilisticAssignment, Integer> m_probID;
    private int m_trID = 0;
    private int m_dummyProbID = 0;
    private boolean m_alreadyInit = false;
    private StringBuilder m_smtProg = new StringBuilder();
    private Map<NondeterministicAssignment, Integer> m_ndetID;
    private Map<NondeterministicAction, Integer> m_actionID;
    private NondeterministicAssignment[] m_ndets;
    private NondeterministicAction[] m_acts;

    public SMTInterpolConnector(SamlSystem samlSystem, ProbabilisticAssignment[] probID, NondeterministicAssignment[] ndetID, NondeterministicAction[] actionID){
        Script _m_script = new SMTInterpol();
        try {
            //TODO: Dustin sagen, dass das ne mega geile Idee ist :)
			m_script = new LoggingScript(_m_script, "src/test/resources/smtinterpol_log.txt", true);
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

        m_script.setOption(":interactive-mode", true);
        m_script.setOption(":produce-assignments", true);
        m_script.setOption(":verbosity", 0);

        m_probID = new HashMap<>();
        m_alreadyDeclared = new LinkedList<>();
        m_alreadyDeclaredDash = new LinkedList<>();
        
        m_ndetID = new HashMap<NondeterministicAssignment, Integer>();
        
        m_actionID = new HashMap<NondeterministicAction, Integer>();
        
        m_ndets = new NondeterministicAssignment[ndetID.length];
        
        m_acts = new NondeterministicAction[actionID.length];
        
        //we have to look the stuff up so change from an array into a hash map
        for(int i=0; i<probID.length; i++){
            m_probID.put(probID[i], new Integer(i));
        }
        for (int i = 0; i < ndetID.length; i++) {
        	m_ndetID.put(ndetID[i], new Integer(i));
        	m_ndets[i] = ndetID[i];
        }
        for (int i = 0; i < actionID.length; i++) {
        	m_actionID.put(actionID[i], new Integer(i));
        	m_acts[i] = actionID[i];
        }

        m_script.setLogic(Logics.QF_UFLIRA);
        m_requiredStateVars = new LinkedList<Declaration>();

        init(samlSystem, this.m_script);
    }


    private HashMap<String, Integer> getState(HashMap<String, HashMap<Integer, String>> _ce, int _step){
        HashMap<String, Integer> ret = new HashMap<>();

        for (Map.Entry<String, HashMap<Integer, String>> it : _ce.entrySet()){
            ret.put(it.getKey(),new Integer(it.getValue().get(_step)));
        }
        return ret;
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
            ret.add(new Integer(probs[i]));
        }
        return ret;
    }

    public List<Integer> retrieveProbAssignments(NuSMVCounterExample ce) {
        int[] probs = new int[m_probID.size()];
        SimulatorHistoryState state = ce.getHistory().getCurrentState();
        int k = 0;
        while (state.getPreviousState() != null) {
//            System.out.println("*************************************");
//            System.out.println("Step " + k++);
            this.m_script.push(1);

            addState(state, true, this.m_script);
            state = state.getPreviousState();
            addState(state, false, this.m_script);
            this.m_script.checkSat();

//            System.out.println(this.m_script.getAssignment().getNumFalseAssignments());
//            System.out.println(this.m_script.getAssignment().getNumTrueAssignments());
//            System.out.println(this.m_script.getAssignment().getFalseAssignments());
//            System.out.println("True Assignments:");
//            Iterables.filter(this.m_script.getAssignment().getTrueAssignments(), a -> !a.contains("p")).forEach( b -> System.out.print(b.toString() + " , "));
//            System.out.println();
//            Iterables.filter(this.m_script.getAssignment().getTrueAssignments(), a -> a.contains("p")).forEach( b -> System.out.print(b.toString() + " , "));
//            System.out.println("<--True Assignments\n");
            // we have to transform the Iterable<String> from assignments into a list because we need to lookup whether for an occuring probassign the corresponding condition is within the list
            List<String> trueAssignments = new LinkedList<>();
            this.m_script.getAssignment().getTrueAssignments().forEach(a -> trueAssignments.add(a));

            System.out.println("Valid Prob Ass:");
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

        System.out.println("ProbArray: ");
        LinkedList<Integer> ret = new LinkedList<>();
        for (int i = 0; i < probs.length; i++){
            ret.add(new Integer(probs[i]));
            System.out.print(probs[i] + " , ");
        }
        System.out.println();
        return ret;
    }
    
    public Map<List<Byte>,int[]> retrieveNDetAssignments(NuSMVCounterExample ce){
    	
//    	int[] ndets = new int[m_probID.size()];
        SimulatorHistoryState state = ce.getHistory().getCurrentState();
        int k = 0;
        Map<List<Byte>, int[]> retrMap = new HashMap<>();
        while (state.getPreviousState() != null) {
//            System.out.println("*************************************");
//            System.out.println("Step " + k++);
            this.m_script.push(1);
            
//            int[] actions =

            addState(state, true, this.m_script);
            state = state.getPreviousState();
            addState(state, false, this.m_script);
            List<Byte> current = SamlStateHelper.getStateVector(state);
            int[] ocurrence = new int[m_ndetID.size()];            
            this.m_script.checkSat();

//            System.out.println(this.m_script.getAssignment().getNumFalseAssignments());
//            System.out.println(this.m_script.getAssignment().getNumTrueAssignments());
//            System.out.println(this.m_script.getAssignment().getFalseAssignments());
//            System.out.println("True Assignments:");
//            Iterables.filter(this.m_script.getAssignment().getTrueAssignments(), a -> !a.contains("p")).forEach( b -> System.out.print(b.toString() + " , "));
//            System.out.println();
//            Iterables.filter(this.m_script.getAssignment().getTrueAssignments(), a -> a.contains("p")).forEach( b -> System.out.print(b.toString() + " , "));
//            System.out.println("<--True Assignments\n");
            // we have to transform the Iterable<String> from assignments into a list because we need to lookup whether for an occuring probassign the corresponding condition is within the list
            List<String> trueAssignments = new LinkedList<>();
            this.m_script.getAssignment().getTrueAssignments().forEach(a -> trueAssignments.add(a));

            System.out.println("Valid ndet Ass:");
            boolean hasNdet = false;
            for (String a : this.m_script.getAssignment().getTrueAssignments()) {
                if (a.contains("n_")){//is a probabilistic assignment
//                    System.out.println(a.substring(0,a.indexOf("p_")));
//                    System.out.println(a.substring(a.indexOf("p_")));
//                    if(trueAssignments.contains(a.substring(0,a.indexOf("p_")))){
////                        System.out.print(a + ", ");
//                        probs[Integer.parseInt(a.substring(a.indexOf("p_")+2))] = probs[Integer.parseInt(a.substring(a.indexOf("p_")+2))] + 1;
//                    }
                	
                	
                	if (trueAssignments.contains(a.substring(0, a.indexOf("n_")))) {
                		System.out.println("ndet: " + a );
                		int index = Integer.parseInt(a.substring(a.indexOf("n_")+2));
                		ocurrence[index] += 1;
                		hasNdet=true;
                	}
                }
            }
//            System.out.println("\n");
            this.m_script.pop(1);
            this.m_alreadyDeclaredDash.clear();
            if (hasNdet) {
	            if (! retrMap.containsKey(current)) {
	            	retrMap.put(current, ocurrence);
	            } else {
	            	for (int i = 0; i < retrMap.get(current).length; i++) {
	            		retrMap.get(current)[i] += ocurrence[i];
	            	}
	            }
            }
        }

        System.out.println("NDetMap: ");
        
//        System.out.println(retrMap.toString());
        for (Entry<List<Byte>, int[]> pair : retrMap.entrySet()) {
        	System.out.println("[" + java.util.Arrays.toString(pair.getKey().toArray()) + " , " + java.util.Arrays.toString(pair.getValue()) + "]");
        }
        System.out.println();
        return retrMap;
    }
    
    public Map<List<Byte>, int[]> retrieveNDetActions(NuSMVCounterExample ce){

        SimulatorHistoryState state = ce.getHistory().getCurrentState();
        int k = 0;
        Map<List<Byte>, int[]> retrMap = new HashMap<>();
        while (state.getPreviousState() != null) {
            this.m_script.push(1);

            addState(state, true, this.m_script);
            state = state.getPreviousState();
            addState(state, false, this.m_script);
            List<Byte> current = SamlStateHelper.getStateVector(state);
            int[] ocurrence = new int[m_ndetID.size()];            
            this.m_script.checkSat();
            
//            int[] componentAssigns = new int[this.m_script.getAssertions().length]; //One Assertion per component. Assumption: Assertions get added in the same order as components are evaluated everywhere else 

            List<String> trueAssignments = new LinkedList<>();
            this.m_script.getAssignment().getTrueAssignments().forEach(a -> trueAssignments.add(a));

            System.out.println("Valid ndet Ass:");
            boolean hasNdet = false;
            for (String a : this.m_script.getAssignment().getTrueAssignments()) {
                if (a.contains("n_")){//is a probabilistic assignment                	
                	
                	if (trueAssignments.contains(a.substring(0, a.indexOf("n_")))) {
                		System.out.println("ndet: " + a );
                		int index = Integer.parseInt(a.substring(a.indexOf("n_")+2));
                		ocurrence[index] += 1;
                		hasNdet=true;
                	}
                }
            }
//            System.out.println("\n");
            this.m_script.pop(1);
            this.m_alreadyDeclaredDash.clear();
            if (hasNdet) {
	            List<NondeterministicAssignment> assigns = new ArrayList<NondeterministicAssignment>();
	            for (int i = 0; i< ocurrence.length; i++) {
	            	if (ocurrence[i] > 0) {
	            		assigns.add(m_ndets[i]);
	            	}
	            }
	            NondeterministicAction act = new NondeterministicAction(assigns, null);
	            boolean contains = false;
	            int index = -1;
	            for (int i = 0; i < m_acts.length; i++) {
	            	if (m_acts[i].equals(act)) {
	            		contains = true;
	            		index = i;
	            		break;
	            	}
	            }
	            if (contains) {
	            	if (! retrMap.containsKey(current)) {
	            		int[] actOcurrence = new int[m_actionID.size()];
//	            		actOcurrence[m_actionID.get(act)] += 1;
//	            		int index = 0;
	            		for (Entry<NondeterministicAction, Integer> entry : m_actionID.entrySet()) {
	            			if (entry.getKey().equals(act)) {
	            				actOcurrence[index] +=1;
	            				break;
	            			}
//	            			index++;
	            		}
	            		retrMap.put(current, actOcurrence);
	            	} else {
//	            		retrMap.get(current)[m_actionID.get(act)] += 1;
//	            		int index = 0;
	            		for (Entry<NondeterministicAction, Integer> entry : m_actionID.entrySet()) {
	            			if (entry.getKey().equals(act)) {
	            				retrMap.get(current)[index] +=1;
	            				break;
	            			}
//	            			index++;
	            		}
	            	}
	            }
            }
        }

        System.out.println("NDetActionMap: ");
        
//        System.out.println(retrMap.toString());
        for (Entry<List<Byte>, int[]> pair : retrMap.entrySet()) {
        	System.out.println("[" + java.util.Arrays.toString(pair.getKey().toArray()) + " , " + java.util.Arrays.toString(pair.getValue()) + "]");
        	for (int i = 0; i < pair.getValue().length; i++) {
        		if (pair.getValue()[i] > 0 ) {
        			System.out.println(i + ": " + m_acts[i].toString());
        		}
        	}
        }
        System.out.println();
        return retrMap;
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

            if (fqn.contains("fmObs")) {
                continue;
            }
            _s.assertTerm(_s.term("=", _s.term(fqn), _s.numeral(new BigInteger(valuation.getValue().toString()))));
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
            System.out.println("Next State: ");
        }else{
            System.out.println("current state: ");
        }
        StringBuffer varName = new StringBuffer();
        StringBuffer val = new StringBuffer();
        StringBuffer out = new StringBuffer();
        for(Map.Entry<Declaration, BigDecimal> valuation : state.getNumericStateValues().entrySet()){
            String fqn = SamlAstHelper.getFQN(valuation.getKey()) + sfx;

            if (fqn.contains("fmObs")) {
                continue;
            }
//            if(!this.m_alreadyDeclaredDash.contains(fqn)) {
//                s.declareFun(fqn, new Sort[0], s.sort("Int"));
//                this.m_alreadyDeclaredDash.add(fqn);
//            }
            s.assertTerm(s.term("=", s.term(fqn), s.numeral(valuation.getValue().toBigInteger())));
            varName.append(fqn).append("\t").append(", ");
            val.append(valuation.getValue().toBigInteger()).append("\t").append(", ");
        }
        out.append(varName).append("\n");
        out.append(val).append("\n");
        System.out.println(out);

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
        return s.term("and", condition, ass);
    }


    private Term addToScript(NondeterministicAssignments src, Script s) {
        List<Term> disj = new LinkedList<>();

        for(NondeterministicAssignment nondetAss : src.getNondeterministicAssignment()) {
            disj.add(addToScript(nondetAss, s));
        }
        if (disj.size() > 1) {
            Term term =s.term("or", disj.toArray(new Term[disj.size()]));
           
            if (this.m_ndetID.get(src.getNondeterministicAssignment()) != null) {
	            Annotation a = new Annotation(":named", "n_" + this.m_ndetID.get(src.getNondeterministicAssignment()).toString());
	            return s.annotate(term, a);
            } else {
            	return term;
            }
        }
        else
            return disj.get(0);    }


    private Term addToScript(IgnorableNode src, Script s){
        if (src instanceof NondeterministicAssignment) {
            return addToScript((NondeterministicAssignment) src, s);
        }
        if (src instanceof ProbabilisticAssignments) {
            return addToScript((ProbabilisticAssignments) src, s);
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
//            Term test = addToScript(tmp, s);
//            Annotation a = new Annotation(":named", "n_" + this.m_ndetID.get(src).toString());
//            
//            s.annotate(test, a);
//            return test;
//            probs = addToScript(tmp, s);
            return addToScript(tmp, s);
        }
    	Term probs = addToScript(src.getProbabilisticAssignments(), s);
        Annotation a = new Annotation(":named", "c_" + this.m_trID + "n_" + this.m_ndetID.get(src).toString());
        probs = s.annotate(probs, a);
        return probs;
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
        if(src.getProbability() != null){   // probability available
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
        String fqn = SamlAstHelper.getFQN(src.getRef()) + "_dash";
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
        return s.term(src.getRelation().getLiteral(), addToScript(src.getLeft(), s), addToScript(src.getRight(), s));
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
        String fqn = SamlAstHelper.getFQN(src.getElement().getRef());
        if(!this.m_alreadyDeclared.contains(fqn)) {
            s.declareFun(fqn, new Sort[0], sort);
            this.m_alreadyDeclared.add(fqn);
        }

        return s.term(SamlAstHelper.getFQN(src.getElement().getRef()));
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
