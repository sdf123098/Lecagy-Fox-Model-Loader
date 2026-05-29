package com.elfmcys.yesstevemodel.client.animation.condition;

// TODO: SlashBlade compat not ready for 1.12.2
// import rip.ysm.compat.slashblade.SlashBladeCompat;
import net.minecraft.util.EnumHand;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.*;

public class InnerClassify {

    private static final String EMPTY = "";

    public static String doClassifyTest(String str, EntityLivingBase livingEntity, EnumHand interactionHand) {
        String itemType = getItemType(livingEntity.getHeldItem(interactionHand));
        if (!itemType.equals("")) {
            return str + itemType;
        }
        return "";
    }

    public static String getItemType(ItemStack itemStack) {
        Item item = itemStack.getItem();
        // TODO: SlashBlade compat not ready for 1.12.2
        // if (SlashBladeCompat.isSlashBladeItem(itemStack)) {
        //     return "slashblade";
        // }
        if (item instanceof ItemSword) {
            return "sword";
        }
        // TODO: Compat removed - no 1.12.2 version (TouhouLittleMaidCompat)
//        if (TouhouLittleMaidCompat.isMaidItem(item)) {
//            return "gohei";
//        }
        if (item instanceof ItemAxe) {
            return "axe";
        }
        if (item instanceof ItemPickaxe) {
            return "pickaxe";
        }
        if (item instanceof ItemSpade) {
            return "shovel";
        }
        if (item instanceof ItemHoe) {
            return "hoe";
        }
        if (item instanceof ItemShield) {
            return "shield";
        }
        // CrossbowItem does not exist in 1.12.2 (crossbows added in 1.14)
        // if (item instanceof CrossbowItem) {
        //     return "crossbow";
        // }
        if (item instanceof ItemBow) {
            return "bow";
        }
        if (item instanceof ItemFishingRod) {
            return "fishing_rod";
        }
        // TridentItem does not exist in 1.12.2 (tridents added in 1.13)
        // if (item instanceof TridentItem) {
        //     return "spear";
        // }
        if (item instanceof ItemSplashPotion) {
            return "throwable_potion";
        }
        return "";
    }
}