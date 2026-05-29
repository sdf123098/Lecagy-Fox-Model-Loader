package com.elfmcys.yesstevemodel.geckolib3.geo;

import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.render.built.GeoModel;
import com.elfmcys.yesstevemodel.util.math.Matrix3f;
import com.elfmcys.yesstevemodel.util.math.Matrix4f;
import com.elfmcys.yesstevemodel.util.math.Vector3f;
import com.elfmcys.yesstevemodel.util.math.Vector4f;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

public class NativeModelRenderer {

    private static final ThreadLocal<FloatBuffer> MODELVIEW_BUFFER = ThreadLocal.withInitial(() -> BufferUtils.createFloatBuffer(16));
    private static final ThreadLocal<FloatBuffer> PROJECTION_BUFFER = ThreadLocal.withInitial(() -> BufferUtils.createFloatBuffer(16));
    private static final ThreadLocal<float[]> MODELVIEW_ARRAY = ThreadLocal.withInitial(() -> new float[16]);
    private static final ThreadLocal<float[]> PROJECTION_ARRAY = ThreadLocal.withInitial(() -> new float[16]);

    /**
     * Renders the mesh by submitting vertices to the given BufferBuilder.
     * Captures the current GL modelview and projection matrices internally.
     */
    public static void renderMesh(BufferBuilder buffer, GeoModel model, float[] boneParams, float[] stateBuffer, int textureIndex, int renderPartMask, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        renderMesh(buffer, model, boneParams, stateBuffer, textureIndex, renderPartMask, packedLight, packedOverlay, red, green, blue, alpha, null);
    }

    /**
     * Renders the mesh by submitting vertices to the given BufferBuilder.
     * Captures the current GL modelview and projection matrices internally.
     */
    public static void renderMesh(BufferBuilder buffer, GeoModel model, float[] boneParams, float[] stateBuffer, int textureIndex, int renderPartMask, int packedLight, int packedOverlay, float red, float green, float blue, float alpha, ResourceLocation textureLocation) {
        boolean isPreview = ModelPreviewRenderer.isPreview() || ModelPreviewRenderer.isExtraPlayer();
        renderModel(buffer, model, boneParams, stateBuffer, textureIndex, renderPartMask, packedLight, packedOverlay, red, green, blue, alpha, isPreview);
    }

    /**
     * Core Java rendering path. Captures GL matrices, transforms bones on CPU,
     * and submits vertices to the BufferBuilder.
     */
    public static void renderModel(
            BufferBuilder buffer,
            GeoModel mesh,
            float[] boneParams,
            float[] stateBuffer,
            int textureIndex, int renderPartMask,
            int packedLight, int packedOverlay,
            float r, float g, float b, float a,
            boolean isPreview) {

        if (mesh.bakedBones == null || mesh.bakedBones.isEmpty()) return;

        // Capture current GL modelview matrix
        FloatBuffer mvBuf = MODELVIEW_BUFFER.get();
        float[] mvArr = MODELVIEW_ARRAY.get();
        ((java.nio.Buffer) mvBuf).clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, mvBuf);
        ((java.nio.Buffer) mvBuf).flip();
        if (mvBuf.remaining() < 16) return;
        mvBuf.get(mvArr);
        Matrix4f rootPoseMat = new Matrix4f(mvArr);

        // Compute normal matrix from modelview (inverse-transpose of upper-left 3x3)
        Matrix3f rootNormalMC = new Matrix3f();
        rootPoseMat.normal(rootNormalMC);

        // Capture current GL projection matrix
        FloatBuffer pjBuf = PROJECTION_BUFFER.get();
        float[] pjArr = PROJECTION_ARRAY.get();
        ((java.nio.Buffer) pjBuf).clear();
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, pjBuf);
        ((java.nio.Buffer) pjBuf).flip();
        if (pjBuf.remaining() < 16) return;
        pjBuf.get(pjArr);
        Matrix4f projMat = new Matrix4f(pjArr);

        // Scratch matrices (reused per-bone to reduce allocations)
        Matrix4f identityMat = new Matrix4f();
        Matrix4f globalBoneMat = new Matrix4f();
        Matrix4f projBoneMat = new Matrix4f();
        Matrix3f localNormalMat = new Matrix3f();
        Matrix3f globalNormalMat = new Matrix3f();

        Vector4f p1 = new Vector4f();
        Vector4f p2 = new Vector4f();
        Vector4f p3 = new Vector4f();
        Vector4f tempPos = new Vector4f();
        Vector3f tempNorm = new Vector3f();
        Matrix4f[] boneLocalTransforms = new Matrix4f[mesh.bakedBones.size()];
        boolean[] boneVisible = new boolean[mesh.bakedBones.size()];

        for (int i = 0; i < mesh.bakedBones.size(); i++) {
            calculateBoneMatrix(i, mesh.bakedBones, boneParams, boneLocalTransforms, boneVisible, identityMat, stateBuffer);
        }

        // Convert packed light to 1.12.2 lightmap UV coordinates
        int skyLightUV = (packedLight >> 16) & 0xF0;
        int blockLightUV = packedLight & 0xF0;

        int colorR = (int) (r * 255.0f);
        int colorG = (int) (g * 255.0f);
        int colorB = (int) (b * 255.0f);
        int colorA = (int) (a * 255.0f);

        for (int i = 0; i < mesh.bakedBones.size(); i++) {
            if (!boneVisible[i]) {
                continue;
            }

            GeoModel.BakedBone bone = mesh.bakedBones.get(i);
            if (renderPartMask != 0 && bone.partMask != renderPartMask && bone.partMask != 3) {
                continue;
            }

            Matrix4f localBoneMat = boneLocalTransforms[i];
            globalBoneMat.set(rootPoseMat).mul(localBoneMat);
            projBoneMat.set(projMat).mul(globalBoneMat);

            // Normal matrix for this bone
            localBoneMat.normal(localNormalMat);
            globalNormalMat.set(rootNormalMC).mul(localNormalMat);

            // Glow bones use full brightness
            int skyLight = bone.glow ? 0xF0 : skyLightUV;
            int blockLight = bone.glow ? 0xF0 : blockLightUV;

            for (GeoModel.BakedCube cube : bone.cubes) {
                for (GeoModel.BakedQuad quad : cube.quads) {
                    // Backface culling in clip space
                    if (cube.cullable) {
                        p1.set(quad.positions[0].x(), quad.positions[0].y(), quad.positions[0].z(), 1.0f).mul(projBoneMat);
                        p2.set(quad.positions[1].x(), quad.positions[1].y(), quad.positions[1].z(), 1.0f).mul(projBoneMat);
                        p3.set(quad.positions[2].x(), quad.positions[2].y(), quad.positions[2].z(), 1.0f).mul(projBoneMat);
                        float det = p1.x() * (p2.y() * p3.w() - p3.y() * p2.w()) - p2.x() * (p1.y() * p3.w() - p3.y() * p1.w()) + p3.x() * (p1.y() * p2.w() - p2.y() * p1.w());
                        if (det <= 0.0f) {
                            continue;
                        }
                    }
                    tempNorm.set(quad.normal).mul(globalNormalMat).normalize();
                    for (int v = 0; v < 4; v++) {
                        tempPos.set(quad.positions[v].x(), quad.positions[v].y(), quad.positions[v].z(), 1.0f).mul(globalBoneMat);
                        buffer.pos(tempPos.x(), tempPos.y(), tempPos.z())
                              .color(colorR, colorG, colorB, colorA)
                              .tex(quad.uvs[v].x(), quad.uvs[v].y())
                              .lightmap(skyLight, blockLight)
                              .normal(tempNorm.x(), tempNorm.y(), tempNorm.z())
                              .endVertex();
                    }
                }
            }
        }
    }

    /**
     * Recursively computes the bone transform matrix, walking up the parent chain.
     */
    private static Matrix4f calculateBoneMatrix(int idx, java.util.List<GeoModel.BakedBone> bones, float[] boneParams, Matrix4f[] cache, boolean[] visibleCache, Matrix4f rootPose, float[] stateBuffer) {
        if (cache[idx] != null) return cache[idx];

        GeoModel.BakedBone bone = bones.get(idx);
        Matrix4f parentMatrix = rootPose;
        boolean isVisible = true;

        if (bone.parentIdx != -1) {
            parentMatrix = calculateBoneMatrix(bone.parentIdx, bones, boneParams, cache, visibleCache, rootPose, stateBuffer);
            // If parent is invisible, child must also be invisible
            if (!visibleCache[bone.parentIdx]) {
                isVisible = false;
            }
        }

        Matrix4f localMat = new Matrix4f(parentMatrix);

        int pOffset = idx * 12;
        float animRx = boneParams[pOffset];
        float animRy = boneParams[pOffset + 1];
        float animRz = boneParams[pOffset + 2];
        float animTx = boneParams[pOffset + 3];
        float animTy = boneParams[pOffset + 4];
        float animTz = boneParams[pOffset + 5];
        float animSx = boneParams[pOffset + 6];
        float animSy = boneParams[pOffset + 7];
        float animSz = boneParams[pOffset + 8];

        float unk1 = boneParams[pOffset + 9];
        float unk2 = boneParams[pOffset + 10];
        float unk3 = boneParams[pOffset + 11];

        if (animSx == 0.0f && animSy == 0.0f && animSz == 0.0f) {
            isVisible = false;
        }

        localMat.translate(
                (bone.pivotX - animTx) * 0.0625f,
                (bone.pivotY + animTy) * 0.0625f,
                (bone.pivotZ + animTz) * 0.0625f
        );
        localMat.rotateZ(animRz);
        localMat.rotateY(animRy);
        localMat.rotateX(animRx);

        if (animSx != 1.0f || animSy != 1.0f || animSz != 1.0f) {
            localMat.scale(animSx, animSy, animSz);
        }

        if (unk3 == 1.0F && stateBuffer != null && isVisible) {
            int offset = idx * 4;
            if (offset + 2 < stateBuffer.length) {
                stateBuffer[offset + 0] = -localMat.m30 * 16;
                stateBuffer[offset + 1] = localMat.m31 * 16;
                stateBuffer[offset + 2] = localMat.m32 * 16;
            }
        }

        localMat.translate(-bone.pivotX / 16f, -bone.pivotY / 16f, -bone.pivotZ / 16f);

        cache[idx] = localMat;
        visibleCache[idx] = isVisible;
        return localMat;
    }
}
