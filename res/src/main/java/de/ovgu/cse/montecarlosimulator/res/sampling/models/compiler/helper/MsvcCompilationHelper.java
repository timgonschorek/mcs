package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.helper;

public class MsvcCompilationHelper {
   static {
       System.loadLibrary("Setup.Configuration.VC");
   }

   public static String getMSVCPath(){

       return getMsvcPath()[0];
   }

    private static native String[] getMsvcPath();
}
