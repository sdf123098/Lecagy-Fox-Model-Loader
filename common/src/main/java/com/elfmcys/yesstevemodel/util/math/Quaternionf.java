package com.elfmcys.yesstevemodel.util.math;

/**
 * JOML Quaternionf replacement for 1.12.2 (Java 8 compatible).
 * Provides the same API surface as org.joml.Quaternionf.
 */
public class Quaternionf {

    public float x, y, z, w;

    public Quaternionf() {
        this.x = 0;
        this.y = 0;
        this.z = 0;
        this.w = 1;
    }

    public Quaternionf(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Quaternionf(Quaternionf other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
        this.w = other.w;
    }

    public Quaternionf set(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
        return this;
    }

    public Quaternionf set(Quaternionf other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
        this.w = other.w;
        return this;
    }

    public Quaternionf identity() {
        this.x = 0;
        this.y = 0;
        this.z = 0;
        this.w = 1;
        return this;
    }

    public Quaternionf normalize() {
        float len = (float) Math.sqrt(x * x + y * y + z * z + w * w);
        if (len > 1.0E-6F) {
            x /= len;
            y /= len;
            z /= len;
            w /= len;
        }
        return this;
    }

    public Quaternionf conjugate() {
        this.x = -this.x;
        this.y = -this.y;
        this.z = -this.z;
        return this;
    }

    public Quaternionf invert() {
        float norm = x * x + y * y + z * z + w * w;
        if (norm > 1.0E-6F) {
            float invNorm = 1.0f / norm;
            this.x = -this.x * invNorm;
            this.y = -this.y * invNorm;
            this.z = -this.z * invNorm;
            this.w = this.w * invNorm;
        }
        return this;
    }

    public Quaternionf mul(Quaternionf other) {
        float nx = this.w * other.x + this.x * other.w + this.y * other.z - this.z * other.y;
        float ny = this.w * other.y - this.x * other.z + this.y * other.w + this.z * other.x;
        float nz = this.w * other.z + this.x * other.y - this.y * other.x + this.z * other.w;
        float nw = this.w * other.w - this.x * other.x - this.y * other.y - this.z * other.z;
        this.x = nx;
        this.y = ny;
        this.z = nz;
        this.w = nw;
        return this;
    }

    public Quaternionf rotateX(float angle) {
        float rad = (float) Math.toRadians(angle);
        float sin = (float) Math.sin(rad * 0.5f);
        float cos = (float) Math.cos(rad * 0.5f);
        return this.mul(sin, 0, 0, cos);
    }

    public Quaternionf rotateY(float angle) {
        float rad = (float) Math.toRadians(angle);
        float sin = (float) Math.sin(rad * 0.5f);
        float cos = (float) Math.cos(rad * 0.5f);
        return this.mul(0, sin, 0, cos);
    }

    public Quaternionf rotateZ(float angle) {
        float rad = (float) Math.toRadians(angle);
        float sin = (float) Math.sin(rad * 0.5f);
        float cos = (float) Math.cos(rad * 0.5f);
        return this.mul(0, 0, sin, cos);
    }

    public Quaternionf rotateXYZ(float xAngle, float yAngle, float zAngle) {
        return rotateX(xAngle).rotateY(yAngle).rotateZ(zAngle);
    }

    public Quaternionf rotateZYX(float zAngle, float yAngle, float xAngle) {
        return rotateZ(zAngle).rotateY(yAngle).rotateX(xAngle);
    }

    public Quaternionf rotationAxis(float angle, float axisX, float axisY, float axisZ) {
        float rad = (float) Math.toRadians(angle);
        float sin = (float) Math.sin(rad * 0.5f);
        float cos = (float) Math.cos(rad * 0.5f);
        float len = (float) Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
        this.x = (axisX / len) * sin;
        this.y = (axisY / len) * sin;
        this.z = (axisZ / len) * sin;
        this.w = cos;
        return this;
    }

    private Quaternionf mul(float qx, float qy, float qz, float qw) {
        float nx = this.w * qx + this.x * qw + this.y * qz - this.z * qy;
        float ny = this.w * qy - this.x * qz + this.y * qw + this.z * qx;
        float nz = this.w * qz + this.x * qy - this.y * qx + this.z * qw;
        float nw = this.w * qw - this.x * qx - this.y * qy - this.z * qz;
        this.x = nx;
        this.y = ny;
        this.z = nz;
        this.w = nw;
        return this;
    }

    /**
     * Normalized linear interpolation. result = this * (1 - t) + target * t, normalized.
     * JOML-compatible: nlerp(target, t, dest)
     */
    public Quaternionf nlerp(Quaternionf target, float t, Quaternionf dest) {
        float oneMinusT = 1.0f - t;
        float dot = this.x * target.x + this.y * target.y + this.z * target.z + this.w * target.w;
        float sign = dot < 0 ? -1.0f : 1.0f;
        dest.x = this.x * oneMinusT + target.x * t * sign;
        dest.y = this.y * oneMinusT + target.y * t * sign;
        dest.z = this.z * oneMinusT + target.z * t * sign;
        dest.w = this.w * oneMinusT + target.w * t * sign;
        dest.normalize();
        return dest;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ", " + w + ")";
    }
}
