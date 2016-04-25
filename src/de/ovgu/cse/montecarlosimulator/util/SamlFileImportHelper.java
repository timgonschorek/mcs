package de.ovgu.cse.montecarlosimulator.util;

import java.io.File;
import java.io.IOException;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.translation.SamlTransformationException;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.FsamlTranslator;

public class SamlFileImportHelper {
	public static SamlSystem getSamlSystemFromFile(String path) throws IOException, ValidationException, SamlTransformationException {
		File file = new File(path);
		IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
		SamlSystem system = parseHelper.parseURI(file.toURI().toString());
		FsamlTranslator trans = new FsamlTranslator(system);
		StringBuffer transformedSystem = new StringBuffer("");
		trans.translateTree(transformedSystem);
		System.out.println(transformedSystem);
		return parseHelper.parseStringAssumingNoImports(transformedSystem.toString());
	}
}
