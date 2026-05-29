package com.elfmcys.yesstevemodel.util;

import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import org.apache.commons.lang3.StringUtils;

public final class ComponentUtil {
    public static ITextComponent getDisplayName(ModelAssembly modelAssembly, String str) {
        String selectedTexture = modelAssembly.getTextureRegistry().getSelectedTexture();
        if (StringUtils.isBlank(selectedTexture)) {
            return new TextComponentString(str);
        } else {
            return new TextComponentString(selectedTexture);
        }
    }
}
