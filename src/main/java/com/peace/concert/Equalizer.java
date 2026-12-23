package com.peace.concert;

/** Bass = low shelf, treble = high shelf filter, tarpor volume ar limiter. */
public class Equalizer {
    private final Shelf low = new Shelf(200, false);
    private final Shelf high = new Shelf(4000, true);

    public void process(short[] frame, Sound sound) {
        low.set(sound.bass);
        high.set(sound.treble);
        double gain = sound.volume / 100.0;
        for (int i = 0; i < frame.length; i++) {
            double x = high.apply(low.apply(frame[i] / 32768.0)) * gain;
            double a = Math.abs(x);
            if (a > 0.8) x = Math.signum(x) * (0.8 + 0.2 * Math.tanh((a - 0.8) / 0.2));
            frame[i] = (short) (x * 32767);
        }
    }

    private static class Shelf {
        private final double frequency;
        private final boolean isHigh;
        private int db = Integer.MIN_VALUE;
        private double b0, b1, b2, a1, a2, z1, z2;

        Shelf(double frequency, boolean isHigh) {
            this.frequency = frequency;
            this.isHigh = isHigh;
        }

        void set(int value) {
            if (value == db) return;
            db = value;
            double A = Math.pow(10, value / 40.0);
            double w = 2 * Math.PI * frequency / 48000;
            double cos = Math.cos(w);
            double k = 2 * Math.sqrt(A) * Math.sin(w) / Math.sqrt(2);
            double s = isHigh ? -1 : 1;
            double a0 = (A + 1) + s * (A - 1) * cos + k;
            b0 = A * ((A + 1) - s * (A - 1) * cos + k) / a0;
            b1 = s * 2 * A * ((A - 1) - s * (A + 1) * cos) / a0;
            b2 = A * ((A + 1) - s * (A - 1) * cos - k) / a0;
            a1 = s * -2 * ((A - 1) + s * (A + 1) * cos) / a0;
            a2 = ((A + 1) + s * (A - 1) * cos - k) / a0;
        }

        double apply(double x) {
            double y = b0 * x + z1;
            z1 = b1 * x - a1 * y + z2;
            z2 = b2 * x - a2 * y;
            return y;
        }
    }
}
