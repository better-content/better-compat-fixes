package com.bettercontent.bettercompatfixes.compat;

/** Only particles added to Weather2's cloud list opt into distant rendering. */
public interface Weather2Cloud {
    void better_compat_fixes$markCloud();

    // Leave room for the corners of tilted cloud quads before the vanilla far plane.
    static float scale(double distance, float farPlane) {
        float limit = farPlane * 0.8F;
        return limit > 0 && distance > limit ? (float) (limit / distance) : 1.0F;
    }
}
