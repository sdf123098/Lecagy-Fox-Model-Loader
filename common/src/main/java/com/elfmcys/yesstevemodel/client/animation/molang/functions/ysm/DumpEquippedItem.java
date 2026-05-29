package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.LivingEntityFunction;
import com.elfmcys.yesstevemodel.geckolib3.util.MolangUtils;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import net.minecraft.util.ResourceLocation;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;

public class DumpEquippedItem extends LivingEntityFunction {
    @Override
    public Object eval(ExecutionContext<IContext<EntityLivingBase>> context, ArgumentCollection arguments) {
        EntityEquipmentSlot slot;
        ResourceLocation key;
        Enchantment enchantment;
        if (!context.entity().isDebugMode() || (slot = MolangUtils.parseSlotType(context, arguments, 0)) == null) {
            return null;
        }
        ItemStack stack = context.entity().entity().getItemStackFromSlot(slot);
        if (stack.isEmpty() || (key = Item.REGISTRY.getNameForObject(stack.getItem())) == null) {
            return null;
        }
        context.entity().logWarningComponent(new TextComponentString("Display " + stack.getDisplayName()));
        context.entity().logWarningComponent(new TextComponentString("Name " + key.toString()));
        NBTTagCompound stackTag = stack.getTagCompound();
        if (stackTag != null) {
            for (String tagKey : stackTag.getKeySet()) {
                context.entity().logWarningComponent(new TextComponentString("Tag " + tagKey));
            }
        }
        for (NBTBase tag : stack.getEnchantmentTagList()) {
            if (tag instanceof NBTTagCompound) {
                NBTTagCompound compoundTag = (NBTTagCompound) tag;
                ResourceLocation resourceLocationTryParse;
                try {
                    resourceLocationTryParse = new ResourceLocation(compoundTag.getString("id"));
                } catch (Exception e) {
                    resourceLocationTryParse = null;
                }
                if (resourceLocationTryParse != null && (enchantment = Enchantment.REGISTRY.getObject(resourceLocationTryParse)) != null) {
                    String enchName = enchantment.getTranslatedName(compoundTag.getInteger("lvl"));
                    context.entity().logWarningComponent(new TextComponentString("Enchantment: display " + enchName + "  name " + resourceLocationTryParse.toString()));
                }
            }
        }
        return null;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size == 1;
    }
}
