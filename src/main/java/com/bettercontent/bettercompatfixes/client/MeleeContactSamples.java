package com.bettercontent.bettercompatfixes.client;

/** EF basic combos reserve their last two entries for dash and air. Contact samples are animation seconds. */
final class MeleeContactSamples {
    @FunctionalInterface interface Test { boolean at(int shape, float time); }
    private int remaining = 256; // a single HUD evaluation, not a limit on weapon reach

    static int nextIndex(int size, int counter, boolean sprint) {
        if (size < 3) return -1;
        return sprint ? size - 2 : counter >= 0 && counter < size - 2 ? counter : -1;
    }

    boolean hits(float start, float end, float speed, int shapes, int samples, Test test) {
        if (!Float.isFinite(start) || !Float.isFinite(end) || start > end || !Float.isFinite(speed)
                || speed <= 0 || shapes < 1 || samples < shapes) return false;
        double dt = .05D * speed;
        while (remaining > 0) {
            float stop = (float)Math.min(end, (Math.floor(start / dt) + 1) * dt);
            if (stop <= start && start < end) stop = (float)Math.min(end, start + dt);
            for (int j = 0; j < samples; j++) {
                if (remaining == 0) return false;
                remaining--;
                float f = samples == 1 ? 1 : (float)j / (samples - 1);
                if (test.at((int)(f * (shapes - 1)), start + (stop - start) * f)) return true;
            }
            if (!(stop > start) || stop >= end) return false;
            start = stop;
        }
        return false;
    }
}
