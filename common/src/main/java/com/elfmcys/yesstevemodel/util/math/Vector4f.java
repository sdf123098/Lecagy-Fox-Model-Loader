package com.elfmcys.yesstevemodel.util.math;

/**
 * JOML Vector4f replacement for 1.12.2 (Java 8 compatible).
 */
public class Vector4f {

    public float x, y, z, w;

    public Vector4f() {
    }

    public Vector4f(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Vector4f(Vector4f other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
        this.w = other.w;
    }

    public Vector4f set(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
        return this;
    }

    public Vector4f mul(Matrix4f mat) {
        float nx = mat.m00 * x + mat.m10 * y + mat.m20 * z + mat.m30 * w;
        float ny = mat.m01 * x + mat.m11 * y + mat.m21 * z + mat.m31 * w;
        float nz = mat.m02 * x + mat.m12 * y + mat.m22 * z + mat.m32 * w;
        float nw = mat.m03 * x + mat.m13 * y + mat.m23 * z + mat.m33 * w;
        this.x = nx;
        this.y = ny;
        this.z = nz;
        this.w = nw;
        return this;
    }

    public float x() { return x; }
    public float y() { return y; }
    public float z() { return z; }
    public float w() { return w; }

    public float get(int index) {
        switch (index) {
            case 0: return x;
            case 1: return y;
            case 2: return z;
            case 3: return w;
            default: throw new IndexOutOfBoundsException("Index: " + index);
        }
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ", " + w + ")";
    }
}
