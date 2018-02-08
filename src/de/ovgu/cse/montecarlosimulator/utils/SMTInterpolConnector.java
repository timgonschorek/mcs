package de.ovgu.cse.montecarlosimulator.utils;

import com.google.gson.JsonObject;
import de.ovgu.cse.vecs.saml.ISamlNode;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.*;
import de.ovgu.cse.vecs.saml.saml.impl.*;
import de.uni_freiburg.informatik.ultimate.logic.*;
import de.uni_freiburg.informatik.ultimate.smtinterpol.smtlib2.SMTInterpol;
import org.eclipse.xtext.EcoreUtil2;

import java.lang.reflect.Array;
import java.util.*;

public class SMTInterpolConnector {
    private Script m_script;
    private LinkedList<Declaration> m_requiredStateVars;
    private Map<ProbabilisticAssignment, Integer> m_probID;
    private boolean m_alreadyInit = false;
    public SMTInterpolConnector(SamlSystem samlSystem, ProbabilisticAssignment[] probID){
        m_script = new SMTInterpol();
        m_script.setOption(":interactive-mode", true);
        m_probID = new HashMap<>();
        //we have to look the staff up so change from an array into a hash map
        for(int i=0; i<m_probID.size(); i++){
            m_probID.put(probID[i], new Integer(i));
        }

        m_script.setLogic(Logics.QF_UFLIRA);
        m_requiredStateVars = new LinkedList<Declaration>();

        init(samlSystem, this.m_script);
    }

    public int[] retrieveProbAssignments(NuSMVCounterExample ce){
        int[] probs = new int[this.m_probID.size()];
        return probs;
    }

    private void init(SamlSystem system, Script s){
        for (Update u: EcoreUtil2.getAllContentsOfType(system.getAst(), Update.class)){
            s.assertTerm(addToScript(u, s));
        }
        this.m_alreadyInit = true;
    }


    private Term addToScript(Update src, Script s) {
        return s.term("and", addToScript(src.getCondition(), s), addToScript(src.getAssignments(), s));
    }


    private Term addToScript(NondeterministicAssignments src, Script s) {
        List<Term> disj = new LinkedList<>();

        for(NondeterministicAssignment nondetAss : src.getNondeterministicAssignment()) {
            disj.add(addToScript(nondetAss, s));
        }
        if (disj.size() > 1)
            return s.term("or", disj.toArray(new Term[disj.size()]));
        else
            return disj.get(0);    }


    private Term addToScript(IgnorableNode src, Script s){
        if (src instanceof NondeterministicAssignment) {
            return addToScript((NondeterministicAssignment) src, s);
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
            return addToScript(tmp, s);
        }
        return addToScript(src.getProbabilisticAssignments(), s);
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
        if(src.getProbability() != null){   // probability available
            nextAss = s.annotate(nextAss, new Annotation("p_" + m_probID.get(src).toString(), m_probID.get(src).intValue()));
        }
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

        return s.term("=", addToScript(src.getNewState(), s), addToScript(src.getValue(), s));
    }


    private Term addToScript(NewState src, Script s) {
        m_requiredStateVars.add(src.getRef());
        String fqn = SamlAstHelper.getFQN(src.getRef()) + "_dash";
        s.declareFun(fqn, new Sort[0],s.sort("Int"));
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
            if (((Constant)tmpNode).getDataType() instanceof BoolDataType){
                sort = s.sort("Bool");
            }
            if (((Constant)tmpNode).getDataType() instanceof DoubleDataType){
                sort = s.sort("Real");
            }
        }

        if(tmpNode instanceof Formula) {
            if (((Constant)tmpNode).getDataType() instanceof BoolDataType){
                sort = s.sort("Bool");
            }
            if (((Constant)tmpNode).getDataType() instanceof DoubleDataType){
                sort = s.sort("Real");
            }
        }
        if(tmpNode instanceof Declaration) {
            m_requiredStateVars.add((Declaration) tmpNode);
        }
        s.declareFun(SamlAstHelper.getFQN(src.getElement().getRef()), new Sort[0], sort);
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
