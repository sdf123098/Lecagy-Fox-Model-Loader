package com.elfmcys.yesstevemodel.util.math;

/**
 * JOML Matrix4f replacement for 1.12.2 (Java 8 compatible).
 * Column-major 4x4 matrix matching JOML's memory layout.
 */
public class Matrix4f {

    // Column-major: m[col][row] -> m00=m[0][0], m01=m[0][1], etc.
    public float m00, m01, m02, m03;
    public float m10, m11, m12, m13;
    public float m20, m21, m22, m23;
    public float m30, m31, m32, m33;

    public Matrix4f() {
        identity();
    }

    public Matrix4f(Matrix4f other) {
        set(other);
    }

    public Matrix4f(float[] arr) {
        // JOML uses column-major float array
        m00 = arr[0];  m01 = arr[1];  m02 = arr[2];  m03 = arr[3];
        m10 = arr[4];  m11 = arr[5];  m12 = arr[6];  m13 = arr[7];
        m20 = arr[8];  m21 = arr[9];  m22 = arr[10]; m23 = arr[11];
        m30 = arr[12]; m31 = arr[13]; m32 = arr[14]; m33 = arr[15];
    }

    public Matrix4f identity() {
        m00 = 1; m01 = 0; m02 = 0; m03 = 0;
        m10 = 0; m11 = 1; m12 = 0; m13 = 0;
        m20 = 0; m21 = 0; m22 = 1; m23 = 0;
        m30 = 0; m31 = 0; m32 = 0; m33 = 1;
        return this;
    }

    public Matrix4f set(Matrix4f other) {
        this.m00 = other.m00; this.m01 = other.m01; this.m02 = other.m02; this.m03 = other.m03;
        this.m10 = other.m10; this.m11 = other.m11; this.m12 = other.m12; this.m13 = other.m13;
        this.m20 = other.m20; this.m21 = other.m21; this.m22 = other.m22; this.m23 = other.m23;
        this.m30 = other.m30; this.m31 = other.m31; this.m32 = other.m32; this.m33 = other.m33;
        return this;
    }

    public Matrix4f set(float[] arr) {
        m00 = arr[0];  m01 = arr[1];  m02 = arr[2];  m03 = arr[3];
        m10 = arr[4];  m11 = arr[5];  m12 = arr[6];  m13 = arr[7];
        m20 = arr[8];  m21 = arr[9];  m22 = arr[10]; m23 = arr[11];
        m30 = arr[12]; m31 = arr[13]; m32 = arr[14]; m33 = arr[15];
        return this;
    }

    public Matrix4f mul(Matrix4f right) {
        float nm00 = m00 * right.m00 + m10 * right.m01 + m20 * right.m02 + m30 * right.m03;
        float nm01 = m01 * right.m00 + m11 * right.m01 + m21 * right.m02 + m31 * right.m03;
        float nm02 = m02 * right.m00 + m12 * right.m01 + m22 * right.m02 + m32 * right.m03;
        float nm03 = m03 * right.m00 + m13 * right.m01 + m23 * right.m02 + m33 * right.m03;
        float nm10 = m00 * right.m10 + m10 * right.m11 + m20 * right.m12 + m30 * right.m13;
        float nm11 = m01 * right.m10 + m11 * right.m11 + m21 * right.m12 + m31 * right.m13;
        float nm12 = m02 * right.m10 + m12 * right.m11 + m22 * right.m12 + m32 * right.m13;
        float nm13 = m03 * right.m10 + m13 * right.m11 + m23 * right.m12 + m33 * right.m13;
        float nm20 = m00 * right.m20 + m10 * right.m21 + m20 * right.m22 + m30 * right.m23;
        float nm21 = m01 * right.m20 + m11 * right.m21 + m21 * right.m22 + m31 * right.m23;
        float nm22 = m02 * right.m20 + m12 * right.m21 + m22 * right.m22 + m32 * right.m23;
        float nm23 = m03 * right.m20 + m13 * right.m21 + m23 * right.m22 + m33 * right.m23;
        float nm30 = m00 * right.m30 + m10 * right.m31 + m20 * right.m32 + m30 * right.m33;
        float nm31 = m01 * right.m30 + m11 * right.m31 + m21 * right.m32 + m31 * right.m33;
        float nm32 = m02 * right.m30 + m12 * right.m31 + m22 * right.m32 + m32 * right.m33;
        float nm33 = m03 * right.m30 + m13 * right.m31 + m23 * right.m32 + m33 * right.m33;
        m00 = nm00; m01 = nm01; m02 = nm02; m03 = nm03;
        m10 = nm10; m11 = nm11; m12 = nm12; m13 = nm13;
        m20 = nm20; m21 = nm21; m22 = nm22; m23 = nm23;
        m30 = nm30; m31 = nm31; m32 = nm32; m33 = nm33;
        return this;
    }

    // this = left * right
    public Matrix4f mul(Matrix4f left, Matrix4f right) {
        this.set(left);
        return this.mul(right);
    }

    public Matrix4f translate(float x, float y, float z) {
        m30 += m00 * x + m10 * y + m20 * z;
        m31 += m01 * x + m11 * y + m21 * z;
        m32 += m02 * x + m12 * y + m22 * z;
        m33 += m03 * x + m13 * y + m23 * z;
        return this;
    }

    public Matrix4f translate(Vector3f vec) {
        return translate(vec.x, vec.y, vec.z);
    }

    public Matrix4f scale(float x, float y, float z) {
        m00 *= x; m01 *= x; m02 *= x; m03 *= x;
        m10 *= y; m11 *= y; m12 *= y; m13 *= y;
        m20 *= z; m21 *= z; m22 *= z; m23 *= z;
        return this;
    }

    public Matrix4f scale(float s) {
        return scale(s, s, s);
    }

    public Matrix4f rotate(float angle, float x, float y, float z) {
        float rad = (float) Math.toRadians(angle);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        float len = (float) Math.sqrt(x * x + y * y + z * z);
        if (len != 1.0f) {
            float invLen = 1.0f / len;
            x *= invLen;
            y *= invLen;
            z *= invLen;
        }
        float oneMinusCos = 1.0f - cos;
        float xy = x * y, xz = x * z, yz = y * z;
        float r00 = cos + x * x * oneMinusCos;
        float r01 = xy * oneMinusCos + z * sin;
        float r02 = xz * oneMinusCos - y * sin;
        float r10 = xy * oneMinusCos - z * sin;
        float r11 = cos + y * y * oneMinusCos;
        float r12 = yz * oneMinusCos + x * sin;
        float r20 = xz * oneMinusCos + y * sin;
        float r21 = yz * oneMinusCos - x * sin;
        float r22 = cos + z * z * oneMinusCos;

        float nm00 = m00 * r00 + m10 * r01 + m20 * r02;
        float nm01 = m01 * r00 + m11 * r01 + m21 * r02;
        float nm02 = m02 * r00 + m12 * r01 + m22 * r02;
        float nm03 = m03 * r00 + m13 * r01 + m23 * r02;
        float nm10 = m00 * r10 + m10 * r11 + m20 * r12;
        float nm11 = m01 * r10 + m11 * r11 + m21 * r12;
        float nm12 = m02 * r10 + m12 * r11 + m22 * r12;
        float nm13 = m03 * r10 + m13 * r11 + m23 * r12;
        m20 = m00 * r20 + m10 * r21 + m20 * r22;
        m21 = m01 * r20 + m11 * r21 + m21 * r22;
        m22 = m02 * r20 + m12 * r21 + m22 * r22;
        m23 = m03 * r20 + m13 * r21 + m23 * r22;
        m00 = nm00; m01 = nm01; m02 = nm02; m03 = nm03;
        m10 = nm10; m11 = nm11; m12 = nm12; m13 = nm13;
        return this;
    }

    public Matrix4f rotateX(float angle) {
        return rotate(angle, 1, 0, 0);
    }

    public Matrix4f rotateY(float angle) {
        return rotate(angle, 0, 1, 0);
    }

    public Matrix4f rotateZ(float angle) {
        return rotate(angle, 0, 0, 1);
    }

    public Matrix4f rotate(Quaternionf quat) {
        float qx = quat.x, qy = quat.y, qz = quat.z, qw = quat.w;
        float r00 = 1 - 2 * (qy * qy + qz * qz);
        float r01 = 2 * (qx * qy + qz * qw);
        float r02 = 2 * (qx * qz - qy * qw);
        float r10 = 2 * (qx * qy - qz * qw);
        float r11 = 1 - 2 * (qx * qx + qz * qz);
        float r12 = 2 * (qy * qz + qx * qw);
        float r20 = 2 * (qx * qz + qy * qw);
        float r21 = 2 * (qy * qz - qx * qw);
        float r22 = 1 - 2 * (qx * qx + qy * qy);

        float nm00 = m00 * r00 + m10 * r01 + m20 * r02;
        float nm01 = m01 * r00 + m11 * r01 + m21 * r02;
        float nm02 = m02 * r00 + m12 * r01 + m22 * r02;
        float nm03 = m03 * r00 + m13 * r01 + m23 * r02;
        float nm10 = m00 * r10 + m10 * r11 + m20 * r12;
        float nm11 = m01 * r10 + m11 * r11 + m21 * r12;
        float nm12 = m02 * r10 + m12 * r11 + m22 * r12;
        float nm13 = m03 * r10 + m13 * r11 + m23 * r12;
        m20 = m00 * r20 + m10 * r21 + m20 * r22;
        m21 = m01 * r20 + m11 * r21 + m21 * r22;
        m22 = m02 * r20 + m12 * r21 + m22 * r22;
        m23 = m03 * r20 + m13 * r21 + m23 * r22;
        m00 = nm00; m01 = nm01; m02 = nm02; m03 = nm03;
        m10 = nm10; m11 = nm11; m12 = nm12; m13 = nm13;
        return this;
    }

    public Matrix4f invert() {
        float s0 = m00 * m11 - m10 * m01;
        float s1 = m00 * m12 - m10 * m02;
        float s2 = m00 * m13 - m10 * m03;
        float s3 = m01 * m12 - m11 * m02;
        float s4 = m01 * m13 - m11 * m03;
        float s5 = m02 * m13 - m12 * m03;
        float c5 = m22 * m33 - m32 * m23;
        float c4 = m21 * m33 - m31 * m23;
        float c3 = m21 * m32 - m31 * m22;
        float c2 = m20 * m33 - m30 * m23;
        float c1 = m20 * m32 - m30 * m22;
        float c0 = m20 * m31 - m30 * m21;
        float det = s0 * c5 - s1 * c4 + s2 * c3 + s3 * c2 - s4 * c1 + s5 * c0;
        if (Math.abs(det) < 1.0E-12F) {
            return this;
        }
        float invDet = 1.0f / det;
        float nm00 = (m11 * c5 - m12 * c4 + m13 * c3) * invDet;
        float nm01 = (-m01 * c5 + m02 * c4 - m03 * c3) * invDet;
        float nm02 = (m31 * s5 - m32 * s4 + m33 * s3) * invDet;
        float nm03 = (-m21 * s5 + m22 * s4 - m23 * s3) * invDet;
        float nm10 = (-m10 * c5 + m12 * c2 - m13 * c1) * invDet;
        float nm11 = (m00 * c5 - m02 * c2 + m03 * c1) * invDet;
        float nm12 = (-m30 * s5 + m32 * s2 - m33 * s1) * invDet;
        float nm13 = (m20 * s5 - m22 * s2 + m23 * s1) * invDet;
        float nm20 = (m10 * c4 - m11 * c2 + m13 * c0) * invDet;
        float nm21 = (-m00 * c4 + m01 * c2 - m03 * c0) * invDet;
        float nm22 = (m30 * s4 - m31 * s2 + m33 * s0) * invDet;
        float nm23 = (-m20 * s4 + m21 * s2 - m23 * s0) * invDet;
        float nm30 = (-m10 * c3 + m11 * c1 - m12 * c0) * invDet;
        float nm31 = (m00 * c3 - m01 * c1 + m02 * c0) * invDet;
        float nm32 = (-m30 * s3 + m31 * s1 - m32 * s0) * invDet;
        float nm33 = (m20 * s3 - m21 * s1 + m22 * s0) * invDet;
        m00 = nm00; m01 = nm01; m02 = nm02; m03 = nm03;
        m10 = nm10; m11 = nm11; m12 = nm12; m13 = nm13;
        m20 = nm20; m21 = nm21; m22 = nm22; m23 = nm23;
        m30 = nm30; m31 = nm31; m32 = nm32; m33 = nm33;
        return this;
    }

    public Matrix4f transpose() {
        float t;
        t = m01; m01 = m10; m10 = t;
        t = m02; m02 = m20; m20 = t;
        t = m03; m03 = m30; m30 = t;
        t = m12; m12 = m21; m21 = t;
        t = m13; m13 = m31; m31 = t;
        t = m23; m23 = m32; m32 = t;
        return this;
    }

    public Vector4f transform(Vector4f v) {
        float nx = m00 * v.x + m10 * v.y + m20 * v.z + m30 * v.w;
        float ny = m01 * v.x + m11 * v.y + m21 * v.z + m31 * v.w;
        float nz = m02 * v.x + m12 * v.y + m22 * v.z + m32 * v.w;
        float nw = m03 * v.x + m13 * v.y + m23 * v.z + m33 * v.w;
        v.x = nx;
        v.y = ny;
        v.z = nz;
        v.w = nw;
        return v;
    }

    public void get(float[] arr) {
        arr[0]  = m00; arr[1]  = m01; arr[2]  = m02; arr[3]  = m03;
        arr[4]  = m10; arr[5]  = m11; arr[6]  = m12; arr[7]  = m13;
        arr[8]  = m20; arr[9]  = m21; arr[10] = m22; arr[11] = m23;
        arr[12] = m30; arr[13] = m31; arr[14] = m32; arr[15] = m33;
    }

    public float get(int row, int col) {
        switch (col) {
            case 0: switch (row) { case 0: return m00; case 1: return m01; case 2: return m02; case 3: return m03; }
            case 1: switch (row) { case 0: return m10; case 1: return m11; case 2: return m12; case 3: return m13; }
            case 2: switch (row) { case 0: return m20; case 1: return m21; case 2: return m22; case 3: return m23; }
            case 3: switch (row) { case 0: return m30; case 1: return m31; case 2: return m32; case 3: return m33; }
        }
        throw new IndexOutOfBoundsException("row=" + row + " col=" + col);
    }

    /**
     * Extract the normal matrix (inverse-transpose of the upper-left 3x3) into dest.
     */
    public void normal(Matrix3f dest) {
        dest.m00 = m00; dest.m01 = m01; dest.m02 = m02;
        dest.m10 = m10; dest.m11 = m11; dest.m12 = m12;
        dest.m20 = m20; dest.m21 = m21; dest.m22 = m22;
        dest.invert().transpose();
    }

    /**
     * Load from a column-major float array (as returned by GL11.glGetFloat).
     */
    public Matrix4f load(float[] arr) {
        // GL returns column-major: [col0row0, col0row1, col0row2, col0row3, col1row0, ...]
        // Our layout: m00=col0row0, m01=col0row1, m02=col0row2, m03=col0row3,
        //             m10=col1row0, m11=col1row1, ...
        m00 = arr[0];  m01 = arr[1];  m02 = arr[2];  m03 = arr[3];
        m10 = arr[4];  m11 = arr[5];  m12 = arr[6];  m13 = arr[7];
        m20 = arr[8];  m21 = arr[9];  m22 = arr[10]; m23 = arr[11];
        m30 = arr[12]; m31 = arr[13]; m32 = arr[14]; m33 = arr[15];
        return this;
    }

    public static Matrix4f fromQuaternion(Quaternionf q) {
        Matrix4f m = new Matrix4f();
        float qx = q.x, qy = q.y, qz = q.z, qw = q.w;
        m.m00 = 1 - 2 * (qy * qy + qz * qz);
        m.m01 = 2 * (qx * qy + qz * qw);
        m.m02 = 2 * (qx * qz - qy * qw);
        m.m10 = 2 * (qx * qy - qz * qw);
        m.m11 = 1 - 2 * (qx * qx + qz * qz);
        m.m12 = 2 * (qy * qz + qx * qw);
        m.m20 = 2 * (qx * qz + qy * qw);
        m.m21 = 2 * (qy * qz - qx * qw);
        m.m22 = 1 - 2 * (qx * qx + qy * qy);
        return m;
    }

    @Override
    public String toString() {
        return "[" + m00 + ", " + m10 + ", " + m20 + ", " + m30 + "]\n" +
               "[" + m01 + ", " + m11 + ", " + m21 + ", " + m31 + "]\n" +
               "[" + m02 + ", " + m12 + ", " + m22 + ", " + m32 + "]\n" +
               "[" + m03 + ", " + m13 + ", " + m23 + ", " + m33 + "]";
    }
}
