package com.elfmcys.yesstevemodel.geckolib3.util;

import com.elfmcys.yesstevemodel.geckolib3.core.processor.IBone;
import com.elfmcys.yesstevemodel.geckolib3.geo.render.built.GeoBone;

import com.elfmcys.yesstevemodel.util.math.Matrix4f;

import net.minecraft.client.renderer.GlStateManager;

import java.util.List;

public final class RenderUtils {

    public static void translateMatrixToBone(IBone bone) {
        GlStateManager.translate((-bone.getPositionX()) / 16f, bone.getPositionY() / 16f, bone.getPositionZ() / 16f);
    }

    public static void rotateMatrixAroundBone(IBone bone) {
        if (bone.getRotationZ() != 0.0F) {
            GlStateManager.rotate((float) Math.toDegrees(bone.getRotationZ()), 0, 0, 1);
        }
        if (bone.getRotationY() != 0.0F) {
            GlStateManager.rotate((float) Math.toDegrees(bone.getRotationY()), 0, 1, 0);
        }
        if (bone.getRotationX() != 0.0F) {
            GlStateManager.rotate((float) Math.toDegrees(bone.getRotationX()), 1, 0, 0);
        }
    }

    public static boolean scaleMatrixForBone(IBone bone) {
        float scaleX = bone.getScaleX();
        float scaleY = bone.getScaleY();
        float scaleZ = bone.getScaleZ();
        GlStateManager.scale(scaleX, scaleY, scaleZ);
        return scaleX == 0 && scaleY == 0 && scaleZ == 0;
    }

    public static void translateToPivotPoint(IBone bone) {
        GlStateManager.translate(bone.getPivotX() / 16f, bone.getPivotY() / 16f, bone.getPivotZ() / 16f);
    }

    public static void translateAwayFromPivotPoint(IBone bone) {
        GlStateManager.translate(-bone.getPivotX() / 16f, -bone.getPivotY() / 16f, -bone.getPivotZ() / 16f);
    }

    public static void translateAndRotateMatrixForBone(IBone bone) {
        translateToPivotPoint(bone);
        rotateMatrixAroundBone(bone);
    }

    public static boolean prepMatrixForBone(IBone bone) {
        translateMatrixToBone(bone);
        translateToPivotPoint(bone);
        rotateMatrixAroundBone(bone);
        boolean scaleMatrixForBone = scaleMatrixForBone(bone);
        translateAwayFromPivotPoint(bone);
        return scaleMatrixForBone;
    }

    public static boolean prepMatrixForLocator(List<? extends IBone> locatorHierarchy) {
        boolean scaleCheck = false;
        for (int i = 0; i < locatorHierarchy.size() - 1; i++) {
            boolean result = RenderUtils.prepMatrixForBone(locatorHierarchy.get(i));
            if (result) {
                scaleCheck = true;
            }
        }
        IBone lastBone = locatorHierarchy.get(locatorHierarchy.size() - 1);
        RenderUtils.translateMatrixToBone(lastBone);
        RenderUtils.translateToPivotPoint(lastBone);
        RenderUtils.rotateMatrixAroundBone(lastBone);
        RenderUtils.scaleMatrixForBone(lastBone);
        return scaleCheck;
    }

    // --- Matrix4f-based methods (used for CPU-side bone transforms, no GL state) ---

    public static Matrix4f invertAndMultiplyMatrices(Matrix4f baseMatrix, Matrix4f inputMatrix) {
        inputMatrix = new Matrix4f(inputMatrix);
        inputMatrix.invert();
        inputMatrix.mul(baseMatrix);
        return inputMatrix;
    }

    public static Matrix4f[] updateMatrices(List<GeoBone> bones, float[] boneParams, Matrix4f rootPose) {
        int boneCount = bones.size();
        Matrix4f[] poses = new Matrix4f[boneCount];

        for (int i = 0; i < boneCount; i++) {
            GeoBone bone = bones.get(i);

            Matrix4f currentMatrix = new Matrix4f(bone.parentIdx == -1 ? rootPose : poses[bone.parentIdx]);

            poses[i] = prepMatrixForBone(bones.get(i), currentMatrix, boneParams, i * 12);
        }
        return poses;
    }

    public static Matrix4f prepMatrixForBone(GeoBone bone, Matrix4f pose, float[] boneParams, int boneIdx) {
        final float rotX = boneParams[boneIdx], rotY = boneParams[boneIdx + 1], rotZ = boneParams[boneIdx + 2];
        final float posX = boneParams[boneIdx + 3], posY = boneParams[boneIdx + 4], posZ = boneParams[boneIdx + 5];
        final float scaleX = boneParams[boneIdx + 6], scaleY = boneParams[boneIdx + 7], scaleZ = boneParams[boneIdx + 8];
        final float pivotX = bone.getPivotX(), pivotY = bone.getPivotY(), pivotZ = bone.getPivotZ();

        pose.translate(-posX / 16f, posY / 16f, posZ / 16f);
        pose.translate(pivotX / 16f, pivotY / 16f, pivotZ / 16f);
        if (rotZ != 0.0F) pose.rotateZ(rotZ);
        if (rotY != 0.0F) pose.rotateY(rotY);
        if (rotX != 0.0F) pose.rotateX(rotX);
        if (scaleX != 1.0f || scaleY != 1.0f || scaleZ != 1.0f) {
            pose.scale(scaleX, scaleY, scaleZ);
        }
        pose.translate(-pivotX / 16f, -pivotY / 16f, -pivotZ / 16f);
        return pose;
    }
}
