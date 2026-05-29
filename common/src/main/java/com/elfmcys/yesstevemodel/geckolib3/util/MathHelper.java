package com.elfmcys.yesstevemodel.geckolib3.util;

public class MathHelper {

    public static final float DEG_TO_RAD = ((float) Math.PI / 180.0F);
    public static final float RAD_TO_DEG = (180.0F / (float) Math.PI);

    /**
     * 将角度减小到 -180 到 +180 之间的角度，并进行 360 度检查
     */
    public static float wrapDegrees(float value) {
        value = value % 360.0F;
        if (value >= 180.0F) {
            value -= 360.0F;
        }
        if (value < -180.0F) {
            value += 360.0F;
        }
        return value;
    }

    /**
     * 将角度减小到 -180 到 +180 之间的角度，并进行 360 度检查
     */
    public static double wrapDegrees(double value) {
        value = value % 360.0D;
        if (value >= 180.0D) {
            value -= 360.0D;
        }
        if (value < -180.0D) {
            value += 360.0D;
        }
        return value;
    }

    /**
     * 调整角度，使其值在 [-180, 180]
     */
    public static int wrapDegrees(int angle) {
        angle = angle % 360;
        if (angle >= 180) {
            angle -= 360;
        }
        if (angle < -180) {
            angle += 360;
        }
        return angle;
    }

    /**
     * Linear interpolation between two values.
     */
    public static float lerp(float delta, float start, float end) {
        return start + delta * (end - start);
    }

    /**
     * Linear interpolation between two values (double).
     */
    public static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }

    /**
     * Linear interpolation between two angles (in degrees).
     */
    public static float lerpAngle(float delta, float start, float end) {
        return start + delta * wrapDegrees(end - start);
    }

    /**
     * Rotational linear interpolation between two angles.
     */
    public static float rotLerp(float delta, float start, float end) {
        return start + delta * wrapDegrees(end - start);
    }

    /**
     * Clamp a float value between min and max.
     */
    public static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }

    /**
     * Clamp a double value between min and max.
     */
    public static double clamp(double value, double min, double max) {
        return value < min ? min : (value > max ? max : value);
    }

    /**
     * Floor of a float value, returned as int.
     */
    public static int floor(float value) {
        int i = (int) value;
        return value < i ? i - 1 : i;
    }

    /**
     * Floor of a double value, returned as int.
     */
    public static int floor(double value) {
        int i = (int) value;
        return value < i ? i - 1 : i;
    }

    /**
     * Ceiling of a float value, returned as int.
     */
    public static int ceil(float value) {
        int i = (int) value;
        return value > i ? i + 1 : i;
    }

    /**
     * Ceiling of a double value, returned as int.
     */
    public static int ceil(double value) {
        int i = (int) value;
        return value > i ? i + 1 : i;
    }

    /**
     * Square root of a float value.
     */
    public static float sqrt(float value) {
        return (float) Math.sqrt(value);
    }

    /**
     * Square root of a double value.
     */
    public static double sqrt(double value) {
        return Math.sqrt(value);
    }

    /**
     * Sine of an angle in radians.
     */
    public static float sin(float value) {
        return (float) Math.sin(value);
    }

    /**
     * Cosine of an angle in radians.
     */
    public static float cos(float value) {
        return (float) Math.cos(value);
    }
}