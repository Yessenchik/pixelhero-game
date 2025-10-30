package com.pixelhero.core;

public final class Time {
    public static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}