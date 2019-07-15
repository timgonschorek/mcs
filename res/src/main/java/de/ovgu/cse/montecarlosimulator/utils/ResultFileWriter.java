package de.ovgu.cse.montecarlosimulator.utils;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class ResultFileWriter {

    public static void writeOutput(StringBuilder _output, String _outFilePath) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(_outFilePath));
        try {
            writer.write(_output.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            writer.close();
        }
    }
}
