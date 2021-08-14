package prismevaluator;//import org.apache.commons.cli.ParseException;
//import org.math.plot.utils.Array;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class Evaluate {
    private static class StreamGobbler implements Runnable {
        private InputStream inputStream;
        private Consumer<String> consumer;

        public StreamGobbler(InputStream inputStream, Consumer<String> consumer) {
            this.inputStream = inputStream;
            this.consumer = consumer;
        }

        @Override
        public void run() {
            new BufferedReader(new InputStreamReader(inputStream)).lines()
                    .forEach(System.out::println);
        }
    }
    private static int getIndex(String[] resultLine){
        int index = -1;
        for (String s : resultLine) {
            index++;
            if(s.contains("Iteration")){
                break;
            }
        }
        return index;
    }

    public static String lineToList(BufferedReader reader) throws IOException {

        String line = null;
        List<List<String>> csvData = new ArrayList<>();
        String result = null;

        while ((line = reader.readLine()) != null) {
            System.out.println(line);
            String[] splitted = line.split(" [^\\w]");
            if(Arrays.stream(splitted).anyMatch(s ->s.contains("Result:"))){
                if(splitted[0].contains("Result:")){
                    result = splitted[0].substring(splitted[0].indexOf(':')+1);
                }
            }
        }
        return result;
    }

    public static BigDecimal stringToBigDecimal(String result){

        BigDecimal prismResult = BigDecimal.ZERO;

        prismResult = PrismResult.convertStringExponentialToBigDecimal(result);


        return prismResult;
    }

    public static BigDecimal runPrism(String directory,String windowsCommand ,String cCommand,String arguments1,String arguments2,String arguments3) throws IOException {
        boolean isWindows = System.getProperty("os.name")
                .toLowerCase().startsWith("windows");

//        String plasmaHomeDirectory = "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4";

        ProcessBuilder builder = new ProcessBuilder();
        if (isWindows) {
//            builder.command("cmd.exe", "/c", "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4\\plasmacli.bat launch -m demos\\NPS3\\nps_3faults.plasma.rml:rml -r demos\\NPS3\\nps_3faults.bltl:bltl -a crossentropy -A\"Total samples\"=10000 -A\"Smoothing\"=0.5 -A\"Iterations\"=20 -A\"Nb parameters\"=6 -A\"Initial values\"=true");
            builder.command(windowsCommand,cCommand,arguments1,arguments2,arguments3);
        } else {
            builder.command("sh", "-c", "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4\\plasmacli.bat launch -m demos\\NPS3\\nps_3faults.plasma.rml:rml -r demos\\NPS3\\nps_3faults.bltl:bltl -a crossentropy -A\"Total samples\"=10000 -A\"Smoothing\"=0.5 -A\"Iterations\"=20 -A\"Nb parameters\"=6 -A\"Initial values\"=true -o D:\\de\\SEM4\\6cp\\evaluation\\results.csv");
        }
        builder.directory(new File(directory));
        builder.redirectErrorStream(true);
        Process process = builder.start();
        InputStream is = process.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        String result = lineToList(reader);

        return stringToBigDecimal(result);
    }

}
