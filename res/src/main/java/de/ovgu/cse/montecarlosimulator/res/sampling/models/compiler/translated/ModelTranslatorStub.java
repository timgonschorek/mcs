package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;

import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;

import javax.tools.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.List;

/**
 * \brief Dynamic class loader for java simulation code derived from the passed saml model
 */
public class ModelTranslatorStub {
    static Constructor<?> m_cons;
    public ModelTranslatorStub(String _pathToModel, Modifier.Names _modifier) throws IOException, SamlException {
        Class<?> helloClass = null;

        StringBuffer code = SamlFileHelper.getSimulationCode(_pathToModel, _modifier);
        System.out.println(code);
        // create an empty source file
        String suffix = _modifier.equals(Modifier.Names.MCSCTC) ? ".c" : ".java";
        File sourceFile = File.createTempFile("PathSampler", suffix);
        // generate the source code, using the source filename as the class name
        String classname = sourceFile.getName().split("\\.")[0];
        // write the source code into the source file
        FileWriter writer = new FileWriter(sourceFile);
        writer.write(String.format(code.toString(), classname, classname));
        writer.close();
        if(_modifier.equals(Modifier.Names.MCSCTC)){

        }else {
            // compile the source file
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
            File parentDirectory = sourceFile.getParentFile();
            fileManager.setLocation(StandardLocation.CLASS_OUTPUT, Arrays.asList(parentDirectory));
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(sourceFile));
            Boolean t = compiler.getTask(null, fileManager, null, null, null, compilationUnits).call();
            fileManager.close();
            System.out.println(t);
            // load the compiled class
            URLClassLoader classLoader = URLClassLoader.newInstance(new URL[]{parentDirectory.toURI().toURL()});
            try {
                helloClass = classLoader.loadClass("de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated." + classname);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
        }

        this.m_cons = null;

        try {
            this.m_cons = helloClass.getConstructor(new Class[]{BigDecimal[].class});
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }
     public ISampler getPathSamplerClass(List<BigDecimal> _sampled) throws IOException, SamlException {

        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
        try {
            Object o = m_cons.newInstance(new Object[]{_sampled.toArray(tmp)});
            return  (ISampler)o;
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException e) {
            e.printStackTrace();
        }
        return null;
    }
}