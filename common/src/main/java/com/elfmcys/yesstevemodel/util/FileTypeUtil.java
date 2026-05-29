package com.elfmcys.yesstevemodel.util;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.tuple.Pair;

import net.minecraft.util.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

public final class FileTypeUtil {

    public static final String DEFAULT_MODEL_ID = "default";

    public static final String DEFAULT_TEXTURE = "default";

    private static final Set<String> ARCHIVE_EXTENSIONS = Sets.newHashSet(".zip", ".7z", ".ysm");

    public static int parseHexId(String str) {
        return Integer.parseUnsignedInt(str.substring(0, 8), 16);
    }

    public static Pair<String, String> splitFileNameAndParentDir(String filePath) {
        int lastSlashIndex = filePath.lastIndexOf('/');
        if (lastSlashIndex == -1) {
            return Pair.of(filePath, StringPool.EMPTY);
        }
        return Pair.of(filePath.substring(lastSlashIndex + 1), filePath.substring(0, lastSlashIndex + 1));
    }

    public static String getNameWithoutArchiveExtension(String filePath) {
        String fileName;
        int lastSlashIndex = filePath.lastIndexOf('/');

        if (lastSlashIndex == -1) {
            fileName = filePath;
        } else {
            fileName = filePath.substring(lastSlashIndex + 1);
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 1 || !ARCHIVE_EXTENSIONS.contains(fileName.substring(dotIndex).toLowerCase())) {
            return fileName;
        }
        return fileName.substring(0, dotIndex);
    }

    public static String getFinalPathSegment(String path) {
        if (path == null || path.isEmpty()) {
            return StringPool.EMPTY;
        }

        String trimmedPath = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        int lastSlashIndex = trimmedPath.lastIndexOf('/');

        return lastSlashIndex >= 0 ? trimmedPath.substring(lastSlashIndex + 1) : trimmedPath;
    }

    public static ResourceLocation getPackIconLocation(String str) {
        return new ResourceLocation(YesSteveModel.MOD_ID, "model_pack_icon/" + str.hashCode());
    }

    /**
     * 解析 "match"字段的
     *  "match": [
     *     "minecraft:arrow",
     *     "#minecraft:arrows"
     *  ],
     *  带#的是实体 Tag
     */
    public static Set<ResourceLocation> resolveEntityTypes(String[] strArr) {
        HashSet<ResourceLocation> hashSet = new HashSet<>();
        for (String str : strArr) {
            if (str.startsWith("#")) {
                // Entity tags are not supported in 1.12.2
                continue;
            }
            try {
                ResourceLocation resourceLocation = new ResourceLocation(str);
                hashSet.add(resourceLocation);
            } catch (Exception e) {
                // Invalid resource location format
            }
        }
        return hashSet;
    }
}