package de.ovgu.cse.montecarlosimulator.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import org.eclipse.xtext.validation.CheckMode;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;

public class SamlFileImportHelper {

    
    public static SamlSystem getSamlSystemFromFile( String path ){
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
