package de.ovgu.cse.montecarlosimulator.sampling.models.compiler.translated;

import de.ovgu.cse.montecarlosimulator.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;

import javax.tools.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;

/**
 * \brief Dynamic class loader for java simulation code derived from the passed saml model
 */
public class ModelTranslatorStub {
    static Constructor<?> m_cons;
    public ModelTranslatorStub(String _pathToModel) throws IOException, SamlException {
        StringBuffer javaCode = SamlFileHelper.getSimulationJavaCode(_pathToModel);
        System.out.println(javaCode);
        // create an empty source file
        File sourceFile = File.createTempFile("PathSampler", ".java");
        // generate the source code, using the source filename as the class name
        String classname = sourceFile.getName().split("\\.")[0];
        // write the source code into the source file
        FileWriter writer = new FileWriter(sourceFile);
        writer.write(String.format(javaCode.toString(), classname, classname));
        writer.close();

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
        Class<?> helloClass = null;
        try {
            helloClass = classLoader.loadClass("de.ovgu.cse.montecarlosimulator.sampling.models.compiler.translated." + classname);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        this.m_cons = null;

        try {
            this.m_cons = helloClass.getConstructor(new Class[]{BigDecimal[].class});
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }
     public ISampler getPathSamplerClass(BigDecimal[] _sampled) throws IOException, SamlException {

        try {
            Object o = this.m_cons.newInstance(new Object[]{_sampled});
            return  (ISampler)o;
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException e) {
            e.printStackTrace();
        }
        return null;
    }
}

/*
    public ModelTranslatorStub(String _pathToModel) throws IOException, SamlException {
        StringBuffer javaCode = SamlFileHelper.getSimulationJavaCode(_pathToModel);

        // create an empty source file
        File sourceFile = File.createTempFile("PathSampler", ".java");
        sourceFile.deleteOnExit();

        // generate the source code, using the source filename as the class name
        String classname = sourceFile.getName().split("\\.")[0];

        // write the source code into the source file
        FileWriter writer = new FileWriter(sourceFile);
        writer.write(javaCode.toString());
        writer.close();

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
        URLClassLoader classLoader = URLClassLoader.newInstance(new URL[] { parentDirectory.toURI().toURL() });
        Class<?> helloClass = null;
        try {
            helloClass = classLoader.loadClass("de.ovgu.cse.montecarlosimulator.sampling.models.compiler.translated.PathSampler");//classname);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        // call a method on the loaded class
        Method helloMethod = null;
        try {
            helloMethod = helloClass.getDeclaredMethod("run", int.class);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        try {
            BigDecimal[] _sampled = {new BigDecimal("0.5"), new BigDecimal("0.5") ,new BigDecimal("0.5"),new BigDecimal("0.5"),new BigDecimal("0.5"),new BigDecimal("0.5"),new BigDecimal("0.5"), new BigDecimal("0.5") ,new BigDecimal("0.5"),new BigDecimal("0.5")};
            Constructor<?> cons = helloClass.getConstructor(new Class[] {BigDecimal[].class});

            Object o = cons.newInstance(new Object[]{_sampled});
            ISampler s = (ISampler)o;
            SamplingResult ret = s.run(10);
//            Object ret = helloMethod.invoke(o, 5);
//            System.out.println(((SamplingResult) ret).getProb());
            System.out.println(ret.getProb());
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }
 */