package pathSimulation;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.NuSMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.nusmv.NuSMVTranslator;
/*
 
1. Dir liegt zum Modell ein Eclipse bekanntes IFile Objekt vor:
    -> SamlSystem system = (SamlSystem) modelFile.getAdapter(SamlSystem.class);
2. Du befindest dich in einer Eclipse Umgebung:
    Injector injector = SamlActivator.getInstance().getInjector(SamlActivator.DE_OVGU_CSE_VECS_SAML_SAML);
    SamlParseHelper parseHelper = (SamlParseHelper) injector.getInstance(IParseHelper.class);
    SamlSystem system = parseHelper.parseURI(new File("pfad/zu/modell").toURI().toString());
3. Du befindest dich nicht in einer Eclipse Umgebung:
    SamlParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
    SamlSystem system = parseHelper.parseURI(new File("pfad/zu/modell").toURI().toString());
 
 */

public class Simulate {
	public static void main(String[] args){
		
		String filename = "C:/Users/Matthias/Documents/montecarlosimulator/testfiles/dirk-test.saml";
		int Pathlength = 10;
		
		StringBuilder output = null;
		SamlSystem samlSystem = null;
		
		samlSystem = parseToSamlSystem(filename);
		String parsed = translateAccModel(samlSystem, output);
		getHazardPath(parsed, Pathlength);
		
	
	}
	
	//returns abstract syntax tree of .saml
	private static  SamlSystem parseToSamlSystem(String fileName){
		
		SamlParseHelper parseHelper = (SamlParseHelper) SamlParseHelper.getStandaloneInstance();
		try {
			SamlSystem samlSystem = parseHelper.parseURI((new File(fileName).toURI()).toString());
			return samlSystem;
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		return null;
		
	}
	
	//parses the Saml-System to SMV
	private static String translateAccModel(SamlSystem samlSystem, StringBuilder output){     
		
		
        ModificationStack modifierStack = new ModificationStack( samlSystem, true, NuSMVTranslator.class );
        try {
        	FileWriter writer = new FileWriter("translatedToSMV");
        	
        	modifierStack.performModifications(output);
        	String translated = modifierStack.toString();
            writer.write(translated);
            writer.close();
        	return translated;
        	
        } catch (IOException | SamlException e) {
        	// TODO Auto-generated catch block
        	e.printStackTrace();
        }
        
		return null;
        
    }
	
	//model check with parameters -> returns the hazard of given length
	private static void getHazardPath(String output, int PathLength){
    	//[Pfadlänge] [Nusmv-Datei]
		StringBuilder sb = new StringBuilder();
		sb.append("");
		sb.append(PathLength);
		String strI = sb.toString();
		String[] options = {strI};
		
		NuSMVAdaptor ada = new NuSMVAdaptor(output, options);
		System.out.println("hello world");
		//ada.performTranslationAndModelCheck(output);
		
	}


//    static String readFile(String path, Charset encoding)
//
//    throws IOException
//    {
//    	byte[] encoded = Files.readAllBytes(Paths.get(path));
//    	return new String(encoded, encoding);
//    }

    
//    FileWriter writer = new FileWriter(testFolder + "\\acceptor_" + fileEntry.getName()
//    		.substring(fileEntry.getName().lastIndexOf("_") + 1, fileEntry.getName().lastIndexOf(".saml")) + "_" + i + ".sh");
//    writer.write(content);
//    writer.close();
}