package com.elfmcys.yesstevemodel.util.math;

/**
 * JOML Vector3f replacement for 1.12.2 (Java 8 compatible).
 * Provides the same API surface as org.joml.Vector3f.
 */
public class Vector3f {

    public float x, y, z;

    public Vector3f() {
    }

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f(Vector3f other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
    }

    public Vector3f set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vector3f set(Vector3f other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
        return this;
    }

    public Vector3f add(float x, float y, float z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public Vector3f add(Vector3f other) {
        this.x += other.x;
        this.y += other.y;
        this.z += other.z;
        return this;
    }

    // this + other -> out (JOML compatibility)
    public Vector3f add(Vector3f other, Vector3f out) {
        out.x = this.x + other.x;
        out.y = this.y + other.y;
        out.z = this.z + other.z;
        return out;
    }

    public Vector3f sub(float x, float y, float z) {
        this.x -= x;
        this.y -= y;
        this.z -= z;
        return this;
    }

    public Vector3f sub(Vector3f other) {
        this.x -= other.x;
        this.y -= other.y;
        this.z -= other.z;
        return this;
    }

    // this - other -> out (JOML compatibility)
    public Vector3f sub(Vector3f other, Vector3f out) {
        out.x = this.x - other.x;
        out.y = this.y - other.y;
        out.z = this.z - other.z;
        return out;
    }

    public Vector3f mul(float scalar) {
        this.x *= scalar;
        this.y *= scalar;
        this.z *= scalar;
        return this;
    }

    public Vector3f mul(float x, float y, float z) {
        this.x *= x;
        this.y *= y;
        this.z *= z;
        return this;
    }

    public Vector3f mul(Vector3f other) {
        this.x *= other.x;
        this.y *= other.y;
        this.z *= other.z;
        return this;
    }

    public Vector3f mul(Matrix3f mat) {
        float nx = mat.m00 * x + mat.m10 * y + mat.m20 * z;
        float ny = mat.m01 * x + mat.m11 * y + mat.m21 * z;
        float nz = mat.m02 * x + mat.m12 * y + mat.m22 * z;
        this.x = nx;
        this.y = ny;
        this.z = nz;
        return this;
    }

    public Vector3f div(float scalar) {
        this.x /= scalar;
        this.y /= scalar;
        this.z /= scalar;
        return this;
    }

    public float dot(Vector3f other) {
        return this.x * other.x + this.y * other.y + this.z * other.z;
    }

    public Vector3f cross(Vector3f other) {
        float nx = this.y * other.z - this.z * other.y;
        float ny = this.z * other.x - this.x * other.z;
        float nz = this.x * other.y - this.y * other.x;
        this.x = nx;
        this.y = ny;
        this.z = nz;
        return this;
    }

    public Vector3f normalize() {
        float len = length();
        if (len > 1.0E-6F) {
            this.x /= len;
            this.y /= len;
            this.z /= len;
        }
        return this;
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public float lengthSquared() {
        return x * x + y * y + z * z;
    }

    public float distance(Vector3f other) {
        float dx = this.x - other.x;
        float dy = this.y - other.y;
        float dz = this.z - other.z;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public Vector3f negate() {
        this.x = -this.x;
        this.y = -this.y;
        this.z = -this.z;
        return this;
    }

    /**
     * Fused multiply-add: this = this + a * b
     */
    public Vector3f fma(float a, Vector3f b) {
        this.x += a * b.x;
        this.y += a * b.y;
        this.z += a * b.z;
        return this;
    }

    public Vector3f lerp(Vector3f target, float alpha) {
        this.x += (target.x - this.x) * alpha;
        this.y += (target.y - this.y) * alpha;
        this.z += (target.z - this.z) * alpha;
        return this;
    }

    public Vector3f rotate(Quaternionf quat) {
        // v' = q * v * q^-1
        float qx = quat.x, qy = quat.y, qz = quat.z, qw = quat.w;
        float ix = qw * x + qy * z - qz * y;
        float iy = qw * y + qz * x - qx * z;
        float iz = qw * z + qx * y - qy * x;
        float iw = -qx * x - qy * y - qz * z;
        this.x = ix * qw + iw * (-qx) + iy * (-qz) - iz * (-qy);
        this.y = iy * qw + iw * (-qy) + iz * (-qx) - ix * (-qz);
        this.z = iz * qw + iw * (-qz) + ix * (-qy) - iy * (-qx);
        return this;
    }

    // JOML-compatible accessor methods
    public float x() { return x; }
    public float y() { return y; }
    public float z() { return z; }

    public float get(int index) {
        switch (index) {
            case 0: return x;
            case 1: return y;
            case 2: return z;
            default: throw new IndexOutOfBoundsException("Index: " + index);
        }
    }

    public void set(int index, float value) {
        switch (index) {
            case 0: x = value; break;
            case 1: y = value; break;
            case 2: z = value; break;
            default: throw new IndexOutOfBoundsException("Index: " + index);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vector3f)) return false;
        Vector3f other = (Vector3f) obj;
        return Float.compare(x, other.x) == 0 &&
               Float.compare(y, other.y) == 0 &&
               Float.compare(z, other.z) == 0;
    }

    @Override
    public int hashCode() {
        int result = Float.floatToIntBits(x);
        result = 31 * result + Float.floatToIntBits(y);
        result = 31 * result + Float.floatToIntBits(z);
        return result;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
}
