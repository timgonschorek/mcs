package de.ovgu.cse.montecarlosimulator.util;

import java.io.File;
import java.io.IOException;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;

public class SamlFileImportHelper {
    public static SamlSystem getSamlSystemFromFile( String path ) throws IOException{
    	File file = new File(path);
    	IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
    	return parseHelper.parseURI(file.toURI().toString());
    }      
}
