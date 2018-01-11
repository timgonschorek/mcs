package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.vecs.saml.*;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.FailureTranslator;

import java.io.File;
import java.io.IOException;

public class MonteCarloSimulator {

    /*
    //TODO
    * alle nicht nutzbaren Elemente herausfiltern
    *
    * model check ausführen und counter example generieren
    * probabilistic transitions identifizieren
    * WK optimieren
    * WK anpassen
    * samplig starten!!!
    */
	MonteCarloSimulator(final String modelPath){

	}


    /**
     *
     * @param path
     * @return
     * @throws IOException
     * @throws SamlException
     */
	private static SamlSystem getSamlSystemFromFile(String path) throws IOException, SamlException {
		File file = new File(path);
		IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
		SamlSystem system = parseHelper.parseURI(file.toURI().toString());
		StringBuffer transformedSystem = new StringBuffer("");


		// clean out all failure mode elements
		FailureTranslator trans = new FailureTranslator(system);
		if (trans.isNecessary(null)) {
			ModificationStack2 stack = new ModificationStack2(system, Modifier.Names.FAILURE);
			stack.performModifications(transformedSystem);
			system = parseHelper.parseStringAssumingNoImports(transformedSystem.toString());
			System.out.println(transformedSystem);
		}
		return system;
	}
}
