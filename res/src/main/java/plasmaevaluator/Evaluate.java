package plasmaevaluator;//import org.apache.commons.cli.ParseException;
//import org.math.plot.utils.Array;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class Evaluate {
    public static long lambdas;
    public static int iterationIndex;
    public static int lambdaStartsAt;
    public static int resultIndex;
    public static List<List<String>> csvDataNew = new ArrayList<>();
    public static List<BigDecimal[]> plasmaResultArray = new ArrayList<>();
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

    public static List<List<String>> lineToList(BufferedReader reader) throws IOException {

        boolean startAddingLambdas = false;
        String line = null;
        List<List<String>> csvData = new ArrayList<>();

        while ((line = reader.readLine()) != null) {
            System.out.println(line);


            String[] splitted = line.split("\\|");

            if(Arrays.stream(splitted).anyMatch(s ->s.contains("Name"))){
                lambdas = Arrays.stream(splitted).filter(s -> s.contains("lambda")).count();
                iterationIndex = getIndex(splitted);
                lambdaStartsAt = iterationIndex + 1;
                resultIndex   = iterationIndex - 1;
                startAddingLambdas = true;
                continue;

            }
            if(startAddingLambdas){
                if(Arrays.stream(splitted).anyMatch(s -> s.contains("nps_3faults.plasma.rml"))){
                    List<String> dataLine = new ArrayList<>(splitted.length);
                    dataLine.add(splitted[resultIndex]);
                    dataLine.addAll(Arrays.asList(splitted).subList(lambdaStartsAt, splitted.length));
                    csvData.add(dataLine);
                }

            }

        }
        return csvData;

    }

    public static List<BigDecimal[]> stringToBigDecimal(List<List<String>> csvDataNew){

        List<BigDecimal[]> plasmaResultArray = new ArrayList<>();

        for (List<String> csvdatum : csvDataNew) {
            BigDecimal[] resultArray = new BigDecimal[csvdatum.size()];
            for (int i = 0; i <csvdatum.size() ; i++) {
                if(i == 0){
                    resultArray[i] = BigDecimal.valueOf(Float.parseFloat(csvdatum.get(i).trim()));
                    continue;
                }
                resultArray[i] = PlasmaIterationResult.convertStringExponentialToBigDecimal(csvdatum.get(i));
            }
            plasmaResultArray.add(resultArray);
        }

        return plasmaResultArray;
    }

    public static List<BigDecimal[]> runPlasma(String directory,String windowsCommand ,String cCommand,String arguments) throws IOException {
        boolean isWindows = System.getProperty("os.name")
                .toLowerCase().startsWith("windows");

//        String plasmaHomeDirectory = "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4";

        ProcessBuilder builder = new ProcessBuilder();
        if (isWindows) {
//            builder.command("cmd.exe", "/c", "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4\\plasmacli.bat launch -m demos\\NPS3\\nps_3faults.plasma.rml:rml -r demos\\NPS3\\nps_3faults.bltl:bltl -a crossentropy -A\"Total samples\"=10000 -A\"Smoothing\"=0.5 -A\"Iterations\"=20 -A\"Nb parameters\"=6 -A\"Initial values\"=true");
            builder.command(windowsCommand,cCommand,arguments);
        } else {
            builder.command("sh", "-c", "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4\\plasmacli.bat launch -m demos\\NPS3\\nps_3faults.plasma.rml:rml -r demos\\NPS3\\mean.bltl:bltl -a crossentropy -A\"Total samples\"=10000 -A\"Smoothing\"=0.5 -A\"Iterations\"=20 -A\"Nb parameters\"=6 -A\"Initial values\"=true");
        }
        builder.directory(new File(directory));
        builder.redirectErrorStream(true);
        Process process = builder.start();
        InputStream is = process.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        csvDataNew = lineToList(reader);
        plasmaResultArray = stringToBigDecimal(csvDataNew);

        return plasmaResultArray;
    }

}
