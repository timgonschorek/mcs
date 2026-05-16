package de.ovgu.cse.montecarlosimulator.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimerTest {

    @Test
    void getTimeStringUsesZeroWhenNoSimulationTimeWasRecorded() {
        Timer timer = new Timer();

        assertEquals("0 ms;0 ms;0 ms;0 ms;0 ms", timer.getTimeString());
    }

    @Test
    void getTimeStringConsumesRecordedSimulationTimesAndThenFallsBackToZero() {
        Timer timer = new Timer();
        timer.startMCS();
        timer.startSim();
        timer.endSim();

        assertTrue(timer.getTimeString().matches("0 ms;0 ms;0 ms;0 ms;\\d+ ms"));
        assertEquals("0 ms;0 ms;0 ms;0 ms;0 ms", timer.getTimeString());
    }

    @Test
    void getTimeStringUsesConsistentUnitsForMcsTime() throws InterruptedException {
        Timer timer = new Timer();
        timer.startMCS();
        Thread.sleep(1);
        timer.endMCS();

        assertTrue(timer.getTimeString().matches("\\d+ ms;0 ms;0 ms;0 ms;0 ms"));
    }
}
