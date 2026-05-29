package com.elfmcys.yesstevemodel.client.animation.molang.functions.ctrl;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.util.MolangUtils;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.LivingEntityFunction;
import com.elfmcys.yesstevemodel.client.animation.condition.InnerClassify;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;

import net.minecraft.util.ResourceLocation;

import net.minecraft.util.EnumHand;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;

public class HandRenderFunction extends LivingEntityFunction {

    private static final String PREFIX_ITEM_ID = "$";

    private static final String PREFIX_ITEM_TAG = "#";

    private static final String TYPE_PREFIX = ":";

    private static final String EMPTY_ITEM = "empty";

    private static final int RESULT_FALSE = 0;

    private static final int RESULT_TRUE = 1;

    private final HandItemPredicate handItemPredicate;

    private interface HandItemPredicate {
        boolean test(EntityLivingBase livingEntity, EnumHand interactionHand);
    }

    private HandRenderFunction(HandItemPredicate predicate) {
        this.handItemPredicate = predicate;
    }

    public static HandRenderFunction createAlways() {
        return new HandRenderFunction((entity, interactionHand) -> true);
    }

    public static HandRenderFunction createWhenSwinging() {
        return new HandRenderFunction((entity, interactionHand) -> entity.isSwingInProgress && !entity.isPlayerSleeping());
    }

    public static HandRenderFunction createWhenUsing() {
        return new HandRenderFunction((entity, interactionHand) -> entity.isHandActive() && !entity.isPlayerSleeping());
    }

    @Override
    public Object eval(ExecutionContext<IContext<EntityLivingBase>> context, ArgumentCollection arguments) {
        EntityEquipmentSlot slotType = MolangUtils.parseSlotType(context, arguments, 0);
        if (slotType == null || slotType.getSlotType() == EntityEquipmentSlot.Type.ARMOR) {
            return 0;
        }
        String id = arguments.getAsString(context, 1);
        EntityLivingBase entity = context.entity().entity();
        if (StringUtils.isBlank(id)) {
            return 0;
        }
        ItemStack itemBySlot = entity.getItemStackFromSlot(slotType);
        if (!this.handItemPredicate.test(entity, slotType == EntityEquipmentSlot.OFFHAND ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND)) {
            return 0;
        }
        if (itemBySlot.isEmpty() && id.equals("empty")) {
            return 1;
        }
        String strSubstring = id.substring(1);
        if (id.startsWith(PREFIX_ITEM_ID)) {
            ResourceLocation key = Item.REGISTRY.getNameForObject(itemBySlot.getItem());
            if (key == null) {
                return 0;
            }
            return strSubstring.equals(key.toString()) ? 1 : 0;
        }
        if (id.startsWith(PREFIX_ITEM_TAG)) {
            // TODO: 1.12.2 doesn't have TagKey - commented out
            // TagKey<Item> tag = TagKey.create(Item.REGISTRY, new ResourceLocation(strSubstring));
            // return itemBySlot.is(tag) ? 1 : 0;
            return 0;
        }
        if (id.startsWith(TYPE_PREFIX)) {
            String itemType = InnerClassify.getItemType(itemBySlot);
            if ((!StringUtils.isNotBlank(itemType) || !itemType.equals(strSubstring)) && !itemBySlot.getItemUseAction().name().toLowerCase(Locale.ENGLISH).equals(strSubstring)) {
                return 0;
            }
            return 1;
        }
        return 0;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size == 2 || size == 3;
    }
}