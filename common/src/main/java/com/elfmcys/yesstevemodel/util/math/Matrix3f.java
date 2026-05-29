package com.elfmcys.yesstevemodel.util.math;

/**
 * JOML Matrix3f replacement for 1.12.2 (Java 8 compatible).
 * Column-major 3x3 matrix.
 */
public class Matrix3f {

    public float m00, m01, m02;
    public float m10, m11, m12;
    public float m20, m21, m22;

    public Matrix3f() {
        identity();
    }

    public Matrix3f(Matrix3f other) {
        set(other);
    }

    public Matrix3f identity() {
        m00 = 1; m01 = 0; m02 = 0;
        m10 = 0; m11 = 1; m12 = 0;
        m20 = 0; m21 = 0; m22 = 1;
        return this;
    }

    public Matrix3f set(Matrix3f other) {
        this.m00 = other.m00; this.m01 = other.m01; this.m02 = other.m02;
        this.m10 = other.m10; this.m11 = other.m11; this.m12 = other.m12;
        this.m20 = other.m20; this.m21 = other.m21; this.m22 = other.m22;
        return this;
    }

    public Matrix3f set(Matrix4f mat) {
        this.m00 = mat.m00; this.m01 = mat.m01; this.m02 = mat.m02;
        this.m10 = mat.m10; this.m11 = mat.m11; this.m12 = mat.m12;
        this.m20 = mat.m20; this.m21 = mat.m21; this.m22 = mat.m22;
        return this;
    }

    public Matrix3f transpose() {
        float t;
        t = m01; m01 = m10; m10 = t;
        t = m02; m02 = m20; m20 = t;
        t = m12; m12 = m21; m21 = t;
        return this;
    }

    public Matrix3f invert() {
        float s0 = m00 * m11 - m10 * m01;
        float s1 = m00 * m12 - m10 * m02;
        float s2 = m01 * m12 - m11 * m02;
        float det = s0 * m22 - s1 * m21 + s2 * m20;
        if (Math.abs(det) < 1.0E-12F) {
            return this;
        }
        float invDet = 1.0f / det;
        float nm00 = (m11 * m22 - m21 * m12) * invDet;
        float nm01 = (m21 * m02 - m01 * m22) * invDet;
        float nm02 = (s2) * invDet;
        float nm10 = (m20 * m12 - m10 * m22) * invDet;
        float nm11 = (m00 * m22 - m20 * m02) * invDet;
        float nm12 = (-s1) * invDet;
        float nm20 = (m10 * m21 - m20 * m11) * invDet;
        float nm21 = (m20 * m01 - m00 * m21) * invDet;
        float nm22 = (s0) * invDet;
        m00 = nm00; m01 = nm01; m02 = nm02;
        m10 = nm10; m11 = nm11; m12 = nm12;
        m20 = nm20; m21 = nm21; m22 = nm22;
        return this;
    }

    public Matrix3f mul(Matrix3f right) {
        float nm00 = m00 * right.m00 + m10 * right.m01 + m20 * right.m02;
        float nm01 = m01 * right.m00 + m11 * right.m01 + m21 * right.m02;
        float nm02 = m02 * right.m00 + m12 * right.m01 + m22 * right.m02;
        float nm10 = m00 * right.m10 + m10 * right.m11 + m20 * right.m12;
        float nm11 = m01 * right.m10 + m11 * right.m11 + m21 * right.m12;
        float nm12 = m02 * right.m10 + m12 * right.m11 + m22 * right.m12;
        float nm20 = m00 * right.m20 + m10 * right.m21 + m20 * right.m22;
        float nm21 = m01 * right.m20 + m11 * right.m21 + m21 * right.m22;
        float nm22 = m02 * right.m20 + m12 * right.m21 + m22 * right.m22;
        m00 = nm00; m01 = nm01; m02 = nm02;
        m10 = nm10; m11 = nm11; m12 = nm12;
        m20 = nm20; m21 = nm21; m22 = nm22;
        return this;
    }

    public void get(float[] arr) {
        arr[0] = m00; arr[1] = m01; arr[2] = m02;
        arr[3] = m10; arr[4] = m11; arr[5] = m12;
        arr[6] = m20; arr[7] = m21; arr[8] = m22;
    }

    @Override
    public String toString() {
        return "[" + m00 + ", " + m10 + ", " + m20 + "]\n" +
               "[" + m01 + ", " + m11 + ", " + m21 + "]\n" +
               "[" + m02 + ", " + m12 + ", " + m22 + "]";
    }
}
