package de.ovgu.cse.montecarlosimulator.simulator;

import java.util.HashMap;
import java.util.Map;

import de.ovgu.cse.montecarlosimulator.calculation.exceptions.AlreadyStoppedException;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;

public class PathLogging implements Runnable {
	Map<Integer, StringBuilder> logs = new HashMap<>();

    final Thread thread = new Thread(this);
    boolean isActive = true;


    public PathLogging() {
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Stops execution of calculator, if it's still running. Otherwise throws an
     * {@code AlreadyStoppedException}.
     * 
     * @throws AlreadyStoppedException
     */
    public final void stop() throws AlreadyStoppedException {
        if (!isActive) {
            throw new AlreadyStoppedException();
        }
        isActive = false;
    }

    @Override
    public void run() {
        while (isActive) {
            try {
                Thread.sleep(3L);
            } catch (InterruptedException e) {
                SamlLogger.SIMULATOR.error(e);
            }
        }
    }

    public synchronized void addToPath(int index, String context) {
        if (logs.containsKey(index)) {
        	logs.get(index).append(context);
        } else {
        	StringBuilder log = new StringBuilder(context);
        	logs.put(index, log);
        }
    }
    
    public synchronized void addAtBeggining(int index, String context) {
        if (logs.containsKey(index)) {
        	StringBuilder b = logs.get(index);
        	StringBuilder newBuilder = new StringBuilder(context);
        	newBuilder.append(b);
        	logs.put(index, newBuilder);
        } else {
        	StringBuilder log = new StringBuilder(context);
        	logs.put(index, log);
        }
    }
    
    public String getOutput() {
    	StringBuilder out = new StringBuilder();
    	for (StringBuilder b : logs.values()) {
    		out.append(b + System.lineSeparator());
    	}
    	return out.toString();
    }
}
