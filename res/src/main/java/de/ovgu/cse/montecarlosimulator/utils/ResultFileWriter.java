package de.ovgu.cse.montecarlosimulator.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.Date;

public class ResultFileWriter implements Appendable {
    private BufferedWriter m_writer;

    public ResultFileWriter(String _outFilePath){
//        Date date= new Date();
//        long time = date.getTime();
//        Timestamp ts = new Timestamp(time);
        String fileName = /*ts.getYear() + ts.getMonth() + ts.getDay() + ts.getHours() + ts.getMinutes() + ts.getSeconds() +*/ _outFilePath;
        try {
            m_writer = new BufferedWriter(new FileWriter(new File(fileName)));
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
