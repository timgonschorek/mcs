package de.ovgu.cse.montecarlosimulator.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;

public class SamlFileImportHelper {

    
    public static SamlSystem getSamlSystemFromFile( String path ){
        FileInputStream fis = null;
        SamlSystem imported = null;
        try {
            fis = new FileInputStream( path );
            imported = new SamlParseHelper().parseStream(fis);
 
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
