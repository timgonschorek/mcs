package de.ovgu.cse.montecarlosimulator;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.SamlTranslator;
import de.ovgu.cse.vecs.saml.saml.Assignments;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.DeclarationRange;
import de.ovgu.cse.vecs.saml.saml.Expression;
import de.ovgu.cse.vecs.saml.saml.InsideComponent;
import de.ovgu.cse.vecs.saml.saml.NewState;
import de.ovgu.cse.vecs.saml.saml.NextStateAssignment;
import de.ovgu.cse.vecs.saml.saml.NextStateAssignments;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignments;
import de.ovgu.cse.vecs.saml.saml.Range;
import de.ovgu.cse.vecs.saml.saml.RelationalOperator;
import de.ovgu.cse.vecs.saml.saml.SamlFactory;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.saml.VariableReference;
import de.ovgu.cse.vecs.saml.saml.impl.ComparisonImpl;
import de.ovgu.cse.vecs.saml.saml.impl.NewStateImpl;
import de.ovgu.cse.vecs.saml.saml.impl.NumberLiteralImpl;
import de.ovgu.cse.vecs.saml.saml.impl.SamlFactoryImpl;
import de.ovgu.cse.vecs.saml.saml.impl.VariableReferenceImpl;
import de.ovgu.cse.vecs.saml.services.SamlGrammarAccess.ComparisonElements;

import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;
import org.eclipse.xtext.validation.CheckMode;

public class MonteCarloSimulator {

	public static void main(String[] args) throws ValidationException {
		String filePath = "testfiles/dirk-test.saml";
		
        SamlSystem samlSystem = getSamlSystemFromFile(filePath);
        
        StateMachine stateMachine = samlSystem.getAst();
        
        InsideComponent insideComp = stateMachine.getContent();
        
        EList<Component> compS = insideComp.getComponent();        
        Component comp = compS.get(0);
    
        InsideComponent test = comp.getContent();

        // inspect Declaration
        EList<Declaration> declS=test.getDeclaration();      
        Declaration decl = declS.get(0);
        
        String declName = decl.getName();
        DeclarationRange declRange = decl.getRange();
        Expression rangestart=((Range)declRange).getRangeStart();
        Expression rangeend=((Range)declRange).getRangeEnd();
        Expression declInit = decl.getInit();
        
        // inspect Update
        EList<Update> updateS = test.getUpdate();       
        Update update=updateS.get(0);      
        
        Expression condition=update.getCondition();
        Expression conditionright=((ComparisonImpl)condition).getRight();
        Expression conditionleft=((ComparisonImpl)condition).getLeft();
        
        EList<Assignments> assignmentsS = update.getAssignments();       
        Assignments assignments = assignmentsS.get(0);
        
        ProbabilisticAssignments probabilisticassignments=assignments.getProbabilisticAssignments();
        EList<ProbabilisticAssignment> probabilisticassignmentS=probabilisticassignments.getProbabilisticAssignment();
        ProbabilisticAssignment probabilisticassignment=probabilisticassignmentS.get(1);
        
        Expression probability = probabilisticassignment.getProbability();
        
        NextStateAssignments nextstateassignments = probabilisticassignment.getNextStateAssignments();
        EList<NextStateAssignment> nextstateassignmentS = nextstateassignments.getNextStateAssignment();
        NextStateAssignment nextstateassignment=nextstateassignmentS.get(0); //ok!
        
        NewStateImpl newstate=(NewStateImpl) nextstateassignment.getNewState();
//        Declaration newstatedecl=newstate.basicGetRef(); 
// The previous line cause an error in execution:  
// Exception in thread "main" java.lang.NullPointerException
//     	at de.ovgu.cse.montecarlosimulator.MonteCarloSimulator.main(MonteCarloSimulator.java:89)
        
        
        Expression value=nextstateassignment.getValue();
        
        
        
// printout
               
        System.out.println("a "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( stateMachine ) ) + System.lineSeparator());      
        System.out.println("b "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( insideComp ) ) + System.lineSeparator());
        System.out.println("c "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( comp ) ) + System.lineSeparator());       
        System.out.println("d "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( test ) ) + System.lineSeparator());       
        System.out.println("e "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( decl ) ) + System.lineSeparator());     
        System.out.println("f "+ declName + System.lineSeparator());  
        System.out.println("g "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( declRange ) ) + System.lineSeparator());  
        System.out.println("h "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( rangestart ) ) + System.lineSeparator());  
        System.out.println("i "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( rangeend ) ) + System.lineSeparator());  
        System.out.println("j "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( declInit ) ) + System.lineSeparator());  
        System.out.println("k "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( update ) ) + System.lineSeparator()); 
        System.out.println("l "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( condition ) ) + System.lineSeparator());     
        System.out.println("m "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( conditionleft ) ) + System.lineSeparator());    
        System.out.println("n "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( conditionright ) ) + System.lineSeparator());    
        System.out.println("o "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( assignments ) ) + System.lineSeparator());        
        System.out.println("p "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( probabilisticassignments ) ) + System.lineSeparator());
        System.out.println("q "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( probabilisticassignment ) ) + System.lineSeparator());
        System.out.println("r "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( probability ) ) + System.lineSeparator());
        System.out.println("s "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( nextstateassignments ) ) + System.lineSeparator());
        System.out.println("t "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( nextstateassignment ) ) + System.lineSeparator());
//        System.out.println("u "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( newstate ) ) + System.lineSeparator());
// The previous line cause an Error        
           
// Init SamlFactory        
        SamlFactory samlFactory = new SamlFactoryImpl();
             
// change Declaration 
        
        decl.setName("abs3");
        
        NumberLiteralImpl number1 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number1.setVal( new BigDecimal(2));
        decl.setInit(number1);  
        
        NumberLiteralImpl number2 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number2.setVal( new BigDecimal(7));
        ((Range)decl.getRange()).setRangeEnd(number2);
        
// add Declaration     
        
        Declaration newdecl=samlFactory.createDeclaration();
        Range newrang=samlFactory.createRange();
         
        newdecl.setName("NewDecl");
 
        NumberLiteralImpl number3 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number3.setVal( new BigDecimal(1));
        newdecl.setInit(number3);  
                    
        NumberLiteralImpl number4 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number4.setVal( new BigDecimal(0));
        newrang.setRangeStart(number4);

        NumberLiteralImpl number5 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number5.setVal( new BigDecimal(4));
        newrang.setRangeEnd(number5);
        
        newdecl.setRange(newrang);       
        declS.add(newdecl);
        
// change Update
        
        ((ComparisonImpl)condition).setRelation(RelationalOperator.EQUALS);
        
        NumberLiteralImpl number9 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number9.setVal( new BigDecimal(7));  
        ((ComparisonImpl)condition).setRight(number9);
        
        VariableReference varRef = samlFactory.createVariableReference();
        varRef.setRef(decl );
//        System.out.println("x "+ NodeModelUtils.getTokenText( NodeModelUtils.getNode( varRef ) ) + System.lineSeparator());      
        
//        ((ComparisonImpl)condition).setLeft(varRef);
        
//TODO Dirk: Implementation einer neuen UpdateRegel (add Update)
        
        Update newupdate = samlFactory.createUpdate();
        
        
        //VariableReferenceImpl varRef = (VariableReferenceImpl)samlFactory.createVariableReference();
        //varRef.setRef(newdecl);
        
        
        ComparisonImpl comparison = (ComparisonImpl)samlFactory.createComparison();
        ComparisonElements comparison2;
        
        NumberLiteralImpl number10 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number10.setVal( new BigDecimal(4));      
        comparison.setRight(number10);      
  
        NumberLiteralImpl number11 = (NumberLiteralImpl) samlFactory.createNumberLiteral();
        number11.setVal( new BigDecimal(9));      
        comparison.setLeft(number11);  
        
        comparison.setRelation(RelationalOperator.LESS );
        
        


      //getDeclaration().remove(0);
      //test.getDeclaration().add(decl);
      
      
        
// Init SamlTranslator      
        SamlTranslator trans = new SamlTranslator(samlSystem);
        
        
// 
        StringBuilder out = new StringBuilder();
        try {
         	 //translate( auszugebendes Element, StringBuilder )
	    	trans.translate(test, out);
	    	
	    } catch (SamlTransformationException e) {
		    // TODO Auto-generated catch block
	    	e.printStackTrace();
	    }
        
        System.out.println( out.toString() );

        
        
        System.out.println( ((NumberLiteralImpl)test.getDeclaration().get(0).getInit()).getVal() );
        
        System.out.println( samlSystem.getAst().getContent().getComponent().get(0).getContent().getDeclaration().get(0).getName());
        
        
        
	}
	
	
	
	
	
    private static SamlSystem getSamlSystemFromFile( String path ){
        FileInputStream fis = null;
        SamlSystem imported = null;
        try {
            fis = new FileInputStream( path );
            imported = SamlAstHelper.parseStream(fis, CheckMode.NORMAL_AND_FAST );
 
        } catch (FileNotFoundException e1) {
            e1.printStackTrace();
            System.err.println( "Problems while loading the file " + path );
        }
        catch (IOException e) {
            e.printStackTrace();
            System.err.println( "AST-Helper could not parse FileInputStream: " + fis.toString() );
        }
        
        return imported;
    }	    
}
