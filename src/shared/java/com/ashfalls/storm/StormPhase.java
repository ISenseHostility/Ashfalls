package com.ashfalls.storm;

/** A storm runs CALM, WARNING, ACTIVE, AFTERMATH and back to CALM. */
public enum StormPhase {
    CALM, WARNING, ACTIVE, AFTERMATH;

    public static final StormPhase[] ALL = values();

    public static StormPhase byIndex(long index) {
        return ALL[(int) Math.max(0, Math.min(ALL.length - 1, index))];
    }
}
