package com.elfmcys.yesstevemodel.client.animation.condition;

import com.elfmcys.yesstevemodel.util.EquipmentUtil;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import net.minecraft.util.ResourceLocation;

import net.minecraft.util.EnumHand;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.EnumAction;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Optional;

public class ConditionSwing {

    private static final String EMPTY = "";

    private final int preSize;

    private final String idPre;

    private final String extraPre;

    private final ObjectOpenHashSet<ResourceLocation> idTest = new ObjectOpenHashSet<>();

    private final ObjectOpenHashSet<EnumAction> extraTes = new ObjectOpenHashSet<>();

    private final ObjectOpenHashSet<String> innerTest = new ObjectOpenHashSet<>();

    public ConditionSwing(EnumHand hand) {
        if (hand == EnumHand.MAIN_HAND) {
            this.idPre = "swing$";
            this.extraPre = "swing:";
            this.preSize = 6;
            return;
        }
        this.idPre = "swing_offhand$";
        this.extraPre = "swing_offhand:";
        this.preSize = 14;
    }

    public void addTest(String name) {
        if (name.length() <= this.preSize) {
            return;
        }
        String strSubstring = name.substring(this.preSize);
        if (name.startsWith(this.idPre)) {
            try {
                this.idTest.add(new ResourceLocation(strSubstring));
            } catch (Exception e) {
                /* Invalid resource location */
            }
        }
        // Tag tests not supported in 1.12.2 (no TagKey system)
        if (!name.startsWith(this.extraPre) || strSubstring.equals(EnumAction.NONE.name().toLowerCase(Locale.US))) {
            return;
        }
        Optional<EnumAction> optional = EquipmentUtil.getEnumActionByName(strSubstring);
        optional.ifPresent(extraTes::add);
        this.innerTest.add(name);
    }

    public String doTest(EntityLivingBase entity, EnumHand hand) {
        if (entity.getHeldItem(hand).isEmpty()) {
            return EMPTY;
        }
        String result = doIdTest(entity, hand);
        if (result.isEmpty()) {
            result = doTagTest(entity, hand);
            if (result.isEmpty()) {
                return doExtraTest(entity, hand);
            }
            return result;
        }
        return result;
    }

    private String doIdTest(EntityLivingBase livingEntity, EnumHand interactionHand) {
        if (this.idTest.isEmpty()) {
            return EMPTY;
        }
        ResourceLocation key = Item.REGISTRY.getNameForObject(livingEntity.getHeldItem(interactionHand).getItem());
        if (key != null && this.idTest.contains(key)) {
            return this.idPre + key;
        }
        return EMPTY;
    }

    private String doTagTest(EntityLivingBase livingEntity, EnumHand interactionHand) {
        // Tag tests not supported in 1.12.2 (no TagKey system)
        return EMPTY;
    }

    private String doExtraTest(EntityLivingBase entity, EnumHand hand) {
        if (this.extraTes.isEmpty() && this.innerTest.isEmpty()) {
            return EMPTY;
        }
        String innerName = InnerClassify.doClassifyTest(this.extraPre, entity, hand);
        if (StringUtils.isNotBlank(innerName) && this.innerTest.contains(innerName)) {
            return innerName;
        }
        EnumAction anim = entity.getHeldItem(hand).getItemUseAction();
        if (this.extraTes.contains(anim)) {
            return this.extraPre + anim.name().toLowerCase(Locale.US);
        }
        return EMPTY;
    }
}
