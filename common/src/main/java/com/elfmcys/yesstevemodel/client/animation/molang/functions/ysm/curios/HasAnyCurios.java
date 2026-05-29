package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm.curios;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.LivingEntityFunction;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;
import com.elfmcys.yesstevemodel.util.ThreadLocalItemTagSets;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import org.apache.commons.lang3.StringUtils;

public class HasAnyCurios extends LivingEntityFunction {
    @Override
    public Object eval(ExecutionContext<IContext<EntityLivingBase>> context, ArgumentCollection arguments) {
        String type = arguments.getAsString(context, 0);
        if (StringUtils.isEmpty(type)) {
            return null;
        }
        ReferenceOpenHashSet<Item> referenceOpenHashSet = ThreadLocalItemTagSets.ITEM_SET.get();
        referenceOpenHashSet.clear();
        for (int i = 1; i < arguments.size(); i++) {
            ResourceLocation name = arguments.getResourceLocation(context, i);
            if (name == null) {
                return null;
            }
            Item item = Item.REGISTRY.getObject(name);
            if (item != null) {
                referenceOpenHashSet.add(item);
            }
        }
        // TODO: Compat removed - no 1.12.2 version (CuriosCompat)
        return false;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size > 0;
    }
}
