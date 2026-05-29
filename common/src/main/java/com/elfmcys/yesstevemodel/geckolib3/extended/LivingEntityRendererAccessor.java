package com.elfmcys.yesstevemodel.geckolib3.extended;

import net.minecraft.entity.EntityLivingBase;

/**
 * Accessor interface for living entity renderer methods.
 * In 1.12.2, name tag rendering is handled differently.
 */
public interface LivingEntityRendererAccessor {
    /**
     * Renders a name tag for the entity. In 1.12.2, this is handled by Render.renderLivingLabel.
     */
    void tlm$renderNameTag(EntityLivingBase pEntity, float pEntityYaw, float pPartialTick);
}
