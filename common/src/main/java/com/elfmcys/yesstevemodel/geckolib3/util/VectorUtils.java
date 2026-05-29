package com.elfmcys.yesstevemodel.geckolib3.util;

import net.minecraft.util.math.Vec3d;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.Validate;
import com.elfmcys.yesstevemodel.util.math.Vector3f;

public class VectorUtils {
    public static Vec3d fromArray(double[] array) {
        Validate.validIndex(ArrayUtils.toObject(array), 2);
        return new Vec3d(array[0], array[1], array[2]);
    }

    public static Vector3f fromArray(float[] array) {
        Validate.validIndex(ArrayUtils.toObject(array), 2);
        return new Vector3f(array[0], array[1], array[2]);
    }

    public static Vector3f convertDoubleToFloat(Vec3d vector) {
        return new Vector3f((float) vector.x, (float) vector.y, (float) vector.z);
    }

    public static Vec3d convertFloatToDouble(Vector3f vector) {
        return new Vec3d(vector.x(), vector.y(), vector.z());
    }
}