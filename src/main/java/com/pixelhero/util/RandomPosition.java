package com.pixelhero.util;

import java.util.concurrent.ThreadLocalRandom;

public final class RandomPosition {
    public static double[] any(double w, double h, double margin) {
        var r = ThreadLocalRandom.current();
        double x = r.nextDouble(margin, w - margin);
        double y = r.nextDouble(margin, h - margin);
        return new double[]{x, y};
    }
}