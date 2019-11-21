package de.ovgu.cse.montecarlosimulator.utils;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class ResultFileWriter implements Appendable {
    private BufferedWriter m_writer;

    public ResultFileWriter(String _outFilePath){
        try {
            m_writer = new BufferedWriter(new FileWriter(_outFilePath));
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void finalize(){
        try {
            m_writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void  writeOutput(Appendable _output) {
        try {
            m_writer.write(_output.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void  writeOutput(CharSequence _output) {
        try {
            m_writer.write(_output.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Appendable append(CharSequence csq) throws IOException {
        writeOutput(csq);
        return this;
    }

    @Override
    public Appendable append(CharSequence csq, int start, int end) throws IOException {
        return null;
    }

    @Override
    public Appendable append(char c) throws IOException {
        return null;
    }
}
