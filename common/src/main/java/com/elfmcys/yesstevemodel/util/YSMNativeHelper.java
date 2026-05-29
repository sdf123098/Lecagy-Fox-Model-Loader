package com.elfmcys.yesstevemodel.util;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

public class YSMNativeHelper {
    public static Object createTranslatableComponent(String str, @Nullable Object[] objArr) {
        if (objArr == null || objArr.length == 0) {
            return new TextComponentTranslation(str);
        }
        return new TextComponentTranslation(str, objArr);
    }

    public static Object createLiteralComponent(@Nullable String str) {
        return new TextComponentString(str == null ? StringPool.EMPTY : str);
    }

    public static Object appendComponents(Object obj, Object obj2) {
        return ((ITextComponent) obj).appendSibling((ITextComponent) obj2);
    }

    public static int[] parseTextureIndices(String[] textureNames) {
        HashMap<String, Integer> indexMap = new HashMap<>();
        for(int i = 0; i < textureNames.length; ++i) {
            indexMap.put(textureNames[i] + ".png", i);
        }

        return indexMap.keySet().stream().mapToInt(indexMap::get).toArray();
    }

    @SideOnly(Side.CLIENT)
    public static UUID getClientPlayerUUID() {
        return UUID.fromString(Minecraft.getMinecraft().getSession().getPlayerID());
    }

    public static int getAvailableCpuCores() {
        return Runtime.getRuntime().availableProcessors();
    }
}