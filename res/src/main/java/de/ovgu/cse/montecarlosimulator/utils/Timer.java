package de.ovgu.cse.montecarlosimulator.utils;

import org.apache.commons.lang3.time.StopWatch;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Timer {
    private StopWatch m_watch = new StopWatch();
    private long m_startMCS = 0, m_endMCS = 0;
    private long m_startPath = 0, m_endPath = 0;
    private long m_startOpti = 0, m_endOpti = 0;
    private long m_startDCCA = 0, m_endDCCA = 0;
    private final ThreadLocal<Long> m_startSim = new ThreadLocal<>();

    private List<Long> m_simTimes = Collections.synchronizedList(new LinkedList<>());

    public void startMCS(){
        m_watch.start();
        m_startMCS = m_watch.getTime(TimeUnit.MILLISECONDS);
    }


    public void endMCS(){
        m_endMCS = m_watch.getTime(TimeUnit.MILLISECONDS) - m_startMCS;
    }


    public void startDCCA(){
        m_startDCCA = m_watch.getTime(TimeUnit.MILLISECONDS);
    }


    public void endDCCA(){
        m_endDCCA = m_watch.getTime(TimeUnit.MILLISECONDS) - m_startDCCA;
    }


    public void startPath(){
        m_startPath  = m_watch.getTime(TimeUnit.MILLISECONDS);
    }


    public void endPath(){
        m_endPath = m_watch.getTime(TimeUnit.MILLISECONDS) - m_startPath;
    }


    public void startOpti(){
        m_startOpti  = m_watch.getTime(TimeUnit.MILLISECONDS);
    }


    public void endOpti(){
        m_endOpti = m_watch.getTime(TimeUnit.MILLISECONDS) - m_startOpti;
    }


    public void startSim(){
        m_startSim.set(m_watch.getTime(TimeUnit.MILLISECONDS));
    }


    public void endSim(){
        Long startSim = m_startSim.get();
        if (startSim == null) {
            return;
        }
        long simTime = m_watch.getTime(TimeUnit.MILLISECONDS) - startSim;
        m_simTimes.add(simTime);
        m_startSim.remove();
    }

    public String getMcsTimeAsString(){
        return String.format("%d ms", m_endMCS);
    }

    public String getDccaTimeAsString(){
        return String.format("%d ms", m_endDCCA);
    }

    public String getOptiTimeAsString(){
        return String.format("%d ms", m_endOpti);
    }

    public String getPathTimeAsString(){
        return String.format("%d ms", m_endPath);
    }

    public String getSimTimeAsString(){
        synchronized (m_simTimes) {
            if (m_simTimes.isEmpty()) {
                return "0 ms";
            }
            return String.format("%d ms", m_simTimes.remove(0));
        }
    }

    public long getMcsTime(){
        return m_endMCS;
    }

    public long getDccaTime(){
        return m_endDCCA;
    }

    public long getOptiTime(){
        return m_endOpti;
    }

    public long getPathTime(){
        return m_endOpti;
    }

    public long getSimTime(int _idx){
        synchronized (m_simTimes) {
            return m_simTimes.get(_idx);
        }
    }

    public String getTimeString(){
        return getMcsTimeAsString() + ";"
             + getDccaTimeAsString() + ";"
             + getPathTimeAsString() + ";"
             + getOptiTimeAsString() + ";"
             + getSimTimeAsString();
    }
}
