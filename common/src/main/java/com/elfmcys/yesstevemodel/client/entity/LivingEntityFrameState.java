package com.elfmcys.yesstevemodel.client.entity;

import com.elfmcys.yesstevemodel.geckolib3.core.EntityFrameStateTracker;
import net.minecraft.util.EnumHand;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class LivingEntityFrameState<T extends EntityLivingBase> extends EntityFrameStateTracker<T> {

    // TODO: Compat removed - no 1.12.2 version (ImmersiveMelodiesCompat)
//    private final ImmersiveMelodiesCompat.ImmersiveMelodiesData imData;

    private ItemStack mainHandItem;

    private ItemStack offHandItem;

    public LivingEntityFrameState(T t) {
        super(t);
//        this.imData = new ImmersiveMelodiesCompat.ImmersiveMelodiesData();
        this.mainHandItem = ItemStack.EMPTY;
        this.offHandItem = ItemStack.EMPTY;
    }

    @Override
    public void reset() {
        this.mainHandItem = ItemStack.EMPTY;
        this.offHandItem = ItemStack.EMPTY;
        super.reset();
    }

    @Override
    public void onTimeUpdate(float currentTick, float deltaTick, float partialTick) {
        super.onTimeUpdate(currentTick, deltaTick, partialTick);
        // TODO: Compat removed - no 1.12.2 version (ImmersiveMelodiesCompat)
//        ImmersiveMelodiesCompat.updateMelodyProgress(this.entity, this.imData);
    }

    public ItemStack getHandItemsForAnimation(EnumHand interactionHand) {
        if (interactionHand == EnumHand.MAIN_HAND) {
            return this.mainHandItem;
        }
        return this.offHandItem;
    }

    public void setHandItemsForAnimation(ItemStack itemStack, EnumHand interactionHand) {
        if (interactionHand == EnumHand.MAIN_HAND) {
            this.mainHandItem = itemStack;
        } else {
            this.offHandItem = itemStack;
        }
    }

    // TODO: Compat removed - no 1.12.2 version (ImmersiveMelodiesCompat)
//    public ImmersiveMelodiesCompat.ImmersiveMelodiesData getImmersiveMelodiesData() {
//        return this.imData;
//    }
}