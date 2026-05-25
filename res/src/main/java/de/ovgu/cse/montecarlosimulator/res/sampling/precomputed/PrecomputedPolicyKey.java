package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import java.util.Objects;

/**
 * Lookup key for a precomputed sampling distribution.
 *
 * <p>The failure mask is the abstract state over failure variables. The remaining step count is
 * counted down by the generated simulator while it executes a bounded trace.</p>
 */
public final class PrecomputedPolicyKey {
    private final int failureMask;
    private final int remainingSteps;

    public PrecomputedPolicyKey(int failureMask, int remainingSteps) {
        if (failureMask < 0) {
            throw new IllegalArgumentException("failureMask must be >= 0");
        }
        if (remainingSteps < 0) {
            throw new IllegalArgumentException("remainingSteps must be >= 0");
        }
        this.failureMask = failureMask;
        this.remainingSteps = remainingSteps;
    }

    public int getFailureMask() {
        return failureMask;
    }

    public int getRemainingSteps() {
        return remainingSteps;
    }

    public String serialize() {
        return failureMask + "," + remainingSteps;
    }

    public static PrecomputedPolicyKey parse(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid policy key: " + value);
        }
        return new PrecomputedPolicyKey(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PrecomputedPolicyKey)) return false;
        PrecomputedPolicyKey that = (PrecomputedPolicyKey) o;
        return failureMask == that.failureMask && remainingSteps == that.remainingSteps;
    }

    @Override
    public int hashCode() {
        return Objects.hash(failureMask, remainingSteps);
    }

    @Override
    public String toString() {
        return serialize();
    }
}
