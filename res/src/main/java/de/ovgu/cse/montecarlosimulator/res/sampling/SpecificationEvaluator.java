package de.ovgu.cse.montecarlosimulator.res.sampling;
import de.ovgu.cse.vecs.saml.ISamlNode;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.*;
import de.ovgu.cse.vecs.saml.saml.impl.*;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.uni_freiburg.informatik.ultimate.logic.*;
import de.uni_freiburg.informatik.ultimate.smtinterpol.smtlib2.SMTInterpol;


import java.util.LinkedList;


public class SpecificationEvaluator {
    Spec m_spec;
    Script m_script;
    LinkedList<Declaration> m_requiredStateVars;
    public SpecificationEvaluator(Spec spec){
        m_spec = spec;
        m_script = new SMTInterpol();
        m_script.setOption(":interactive-mode", true);
        m_script.setOption(":verbosity", 0);
        m_script.setOption(":print-success", false);

        m_script.setLogic(Logics.QF_UFLIRA);
        m_requiredStateVars = new LinkedList<Declaration>();

        setSpec(spec);
    }

    public SpecificationEvaluator(SpecificationEvaluator template){
        m_script = template.getScript();
        m_spec = template.getSpec();
        m_requiredStateVars = template.getRequiredStateVars();
    }

    public LinkedList<Declaration> getRequiredStateVars() {
        return m_requiredStateVars;
    }

    public Spec getSpec(){
        return m_spec;
    }


    public Script getScript(){
        return m_script;
    }


    private void setSpec(Spec spec){
        ISamlNode tmpSpec = spec.getContent();
        if(tmpSpec instanceof Next){
            tmpSpec = ((Next)tmpSpec).getFormula();
        }

        if (tmpSpec instanceof BoundedFinally) {
            m_script.assertTerm(addToScript(((BoundedFinallyImpl)tmpSpec).getFormula(), m_script));
            return;
        }
        if( tmpSpec instanceof Finally) {
            m_script.assertTerm(addToScript(((FinallyImpl)tmpSpec).getFormula(), m_script));
            return;
        }

        if (tmpSpec instanceof BoundedGloballyImpl) {
            m_script.assertTerm(m_script.term("not", addToScript(((BoundedGlobally)tmpSpec).getFormula(), m_script)));
            return;
        }
        if( tmpSpec instanceof Globally) {
            m_script.assertTerm(m_script.term("not", addToScript(((GloballyImpl)tmpSpec).getFormula(), m_script)));
            return;
        }

        if( tmpSpec instanceof Hazard){
            m_script.assertTerm(addToScript(((Hazard)tmpSpec).getContent(), m_script));
            return;
        }

        throw new UnsupportedOperationException();
    }

    /**
     *
     * @param state
     * @return  true if the specification is fulfilled, fals otherwise
     */
    public boolean checkState(SimulatorHistoryState state){
        m_script.push(1);
        for(Declaration decl : m_requiredStateVars){
            m_script.assertTerm(m_script.term("=", m_script.term(SamlAstHelper.getFQN(decl)), m_script.decimal(state.getNumericStateValues().get(decl))));
        }
        try {
            switch (m_script.checkSat()) {
                case UNSAT:
//                    System.out.println("unsat");
                    m_script.pop(1);
                    return false;
                case SAT:
                    System.out.println("sat");
                    m_script.pop(1);
                    return true;
                case UNKNOWN:
//                    System.out.println("unknown");
                    m_script.pop(1);
                    throw new RuntimeException("Value of the sat check whithin the spec evaluation is UNKNOWN!");
            }
        } catch (SMTLIBException ex) {
            System.out.println("unknown");
            ex.printStackTrace(System.err);
        }
        throw new RuntimeException("Sat check whithin the spec evaluation not executed!");
    }

/*
 * PARSE EXPRESSIONS
 */
    public Term addToScript(Expression src, Script s) {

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


    private Term addToScript(BoundedFinally src, Script script) { throw new UnsupportedOperationException(); }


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
//            System.out.println(SamlAstHelper.getFQN(src.getElement().getRef()));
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
