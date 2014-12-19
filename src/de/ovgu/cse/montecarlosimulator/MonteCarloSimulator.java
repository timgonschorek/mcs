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
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.InsideComponent;
import de.ovgu.cse.vecs.saml.saml.SamlFactory;
import de.ovgu.cse.vecs.saml.saml.SamlPackage;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.saml.impl.ComparisonImpl;
import de.ovgu.cse.vecs.saml.saml.impl.NumberLiteralImpl;
import de.ovgu.cse.vecs.saml.saml.impl.SamlFactoryImpl;
import de.ovgu.cse.vecs.saml.saml.impl.VariableReferenceImpl;

import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;
import org.eclipse.xtext.validation.CheckMode;

public class MonteCarloSimulator {
	public static void main(String[] args) throws ValidationException {
		String filePath = "testfiles/dirk-test.saml";
		
        SamlSystem samlSystem = getSamlSystemFromFile(filePath);
        
        // hole initiale State Machine
        StateMachine stateMachine = samlSystem.getAst();
		//Saml code eines Knoten anzeigen
        System.out.println(NodeModelUtils.getTokenText( NodeModelUtils.getNode( stateMachine ) ) + System.lineSeparator());
        InsideComponent insideComp = stateMachine.getContent();
        EList<Component> compS = insideComp.getComponent();
        
        Component comp = compS.get(0);
//        System.out.println(NodeModelUtils.getTokenText( NodeModelUtils.getNode( comp ) ) + System.lineSeparator());
        
        InsideComponent test = comp.getContent();
//        System.out.println(NodeModelUtils.getTokenText( NodeModelUtils.getNode( test ) ) + System.lineSeparator());
 
        EList<Update> updateS = test.getUpdate();
        Update update=updateS.get(0);
        
//        System.out.println(NodeModelUtils.getTokenText( NodeModelUtils.getNode( update ) ));
        
        SamlFactory samlFactory = new SamlFactoryImpl();
        
        //TODO Dirk: Implementation einer neuen UpdateRegel
//        NumberLiteralImpl number = (NumberLiteralImpl) samlFactory.createNumberLiteral();
//        
//        number.setVal( new BigDecimal(1));
//        VariableReferenceImpl varRef = (VariableReferenceImpl)samlFactory.createVariableReference();
//        
//        ComparisonImpl comparison = (ComparisonImpl)samlFactory.createComparison();
//        comparison.setLeft(varRef);
        
      NumberLiteralImpl number = (NumberLiteralImpl) samlFactory.createNumberLiteral();
      number.setVal( new BigDecimal(1));

      Declaration decl = test.getDeclaration().get(0);
      decl.setName("abs");

      decl.setInit(number);
//      System.out.println(NodeModelUtils.getTokenText( NodeModelUtils.getNode( decl ) ) + System.lineSeparator());



      //getDeclaration().remove(0);
//      test.getDeclaration().add(decl);
      
      
      SamlTranslator trans = new SamlTranslator(samlSystem);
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
