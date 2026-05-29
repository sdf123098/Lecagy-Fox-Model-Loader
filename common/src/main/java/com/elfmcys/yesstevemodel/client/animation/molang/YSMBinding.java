package com.elfmcys.yesstevemodel.client.animation.molang;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.util.accessors.ProjectileStateAccessor;
import com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm.*;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.binding.ContextBinding;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.geckolib3.util.MathInterpolation;
import com.elfmcys.yesstevemodel.geckolib3.core.EntityFrameStateTracker;
import com.elfmcys.yesstevemodel.util.CameraUtil;
import com.elfmcys.yesstevemodel.util.data.LazySupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.ITextComponent;

import net.minecraft.util.ResourceLocation;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.*;
import net.minecraft.world.EnumSkyBlock;

import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.entity.projectile.EntitySpectralArrow;

import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.world.biome.Biome;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.Loader;

import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;

public class YSMBinding extends ContextBinding {

    public static final LazySupplier<YSMBinding> INSTANCE = new LazySupplier<>(YSMBinding::new);

    private YSMBinding() {
        function("dump_equipped_item", new DumpEquippedItem());
        function("dump_relative_block", new DumpRelativeBlock());
        var("dump_mods", YSMBinding::dumpMods);
        entityVar("dump_effects", YSMBinding::dumpEffects);
        entityVar("dump_biome", YSMBinding::dumpBiome);
        function("mod_version", new ModVersion());
        function("equipped_enchantment_level", new EquippedEnchantmentLevel());
        function("effect_level", new EffectLevel());

        function("relative_block_name", new RelativeBlockName());
        function("relative_block_name_any", new RelativeBlockNameAny());

        function("bone_rot", new BoneRotation());
        function("bone_pos", new BonePosition());
        function("bone_scale", new BoneScale());
        function("bone_pivot_abs", new BonePivotAbs());

        var("head_yaw", ctx -> ctx.data().netHeadYaw);
        var("head_pitch", ctx -> ctx.data().headPitch);

        var("weather", ctx -> getWeather(ctx.level()));
        var("dimension_name", ctx -> ctx.level() != null ? ctx.level().provider.getDimensionType().getName() : "unknown");
        var("fps", ctx -> Minecraft.getDebugFPS());
        var("time_delta", ctx -> ctx.geoInstance().getPositionTracker().getTimeDelta() / 20.0f);
        entityVar("ground_speed2", YSMBinding::getGroundSpeed2);

        entityVar("input_vertical", MathInterpolation::getYawInterpolation);
        entityVar("input_horizontal", MathInterpolation::getPitchInterpolation);

        entityVar("person_view", CameraUtil::getCameraType);
        entityVar("rendering_in_paperdoll", ctx -> ModelPreviewRenderer.isExtraPlayer());
        entityVar("rendering_in_inventory", CameraUtil::isThirdPerson);
        entityVar("block_light", ctx -> ctx.level() != null ? ctx.level().getLightFor(EnumSkyBlock.BLOCK, ctx.entity().getPosition()) : 0);
        entityVar("sky_light", ctx -> ctx.level() != null ? ctx.level().getLightFor(EnumSkyBlock.SKY, ctx.entity().getPosition()) : 0);
        entityVar("is_passenger", ctx -> ctx.entity().isRiding());
        entityVar("is_sleep", ctx -> ctx.entity() instanceof EntityPlayer && ((EntityPlayer) ctx.entity()).isPlayerSleeping());
        entityVar("is_sneak", ctx -> ctx.entity().onGround && ctx.entity().isSneaking());
        entityVar("biome_category", ctx -> getBiomeCategory(ctx.entity()));
        entityVar("is_open_air", ctx -> isOpenAir(ctx.entity()));
        entityVar("eye_in_water", ctx -> ctx.entity().isInsideOfMaterial(net.minecraft.block.material.Material.WATER));
        entityVar("frozen_ticks", ctx -> 0); // 1.12.2 没有冰冻效果
        entityVar("air_supply", ctx -> ctx.entity().getAir());
        entityVar("delta_movement_length", ctx -> {
            double mx = ctx.entity().motionX;
            double my = ctx.entity().motionY;
            double mz = ctx.entity().motionZ;
            return Math.sqrt(mx * mx + my * my + mz * mz);
        });
        livingEntityVar("has_helmet", ctx -> hasEquipment(ctx.entity(), EntityEquipmentSlot.HEAD));
        livingEntityVar("has_chest_plate", ctx -> hasEquipment(ctx.entity(), EntityEquipmentSlot.CHEST));
        livingEntityVar("has_leggings", ctx -> hasEquipment(ctx.entity(), EntityEquipmentSlot.LEGS));
        livingEntityVar("has_boots", ctx -> hasEquipment(ctx.entity(), EntityEquipmentSlot.FEET));
        livingEntityVar("has_mainhand", ctx -> hasEquipment(ctx.entity(), EntityEquipmentSlot.MAINHAND));
        livingEntityVar("has_offhand", ctx -> hasEquipment(ctx.entity(), EntityEquipmentSlot.OFFHAND));
        livingEntityVar("has_elytra", ctx -> ctx.entity().getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == Items.ELYTRA);
        livingEntityVar("is_riptide", ctx -> false); // 1.12.2 没有激流附魔
        livingEntityVar("armor_value", ctx -> ctx.entity().getTotalArmorValue());
        livingEntityVar("hurt_time", ctx -> ctx.entity().hurtTime);
        livingEntityVar("is_close_eyes", ctx -> isCloseEyes(ctx.animationEvent(), ctx.entity()));
        livingEntityVar("on_ladder", ctx -> ctx.entity().isOnLadder());
        livingEntityVar("ladder_facing", new LadderFacing());
        livingEntityVar("arrow_count", ctx -> ctx.entity().getArrowCountInEntity());
        livingEntityVar("stinger_count", ctx -> 0); // 1.12.2 没有蜂刺
        livingEntityVar("entity_type", YSMBinding::getEntityTypeName);
        livingEntityVar("is_player", ctx -> "player".equals(getEntityTypeName(ctx)));
        // TODO: Compat removed - no 1.12.2 version (TouhouLittleMaidCompat)
        livingEntityVar("is_maid", ctx -> false);
        livingEntityVar("food_level", YSMBinding::getFoodLevel);

        livingEntityVar("xxa", YSMBinding::getXxa);
        livingEntityVar("yya", YSMBinding::getYya);
        livingEntityVar("zza", YSMBinding::getZza);

        livingEntityVar("mainhand_charged_crossbow", ctx -> false); // 1.12.2 没有弩
        livingEntityVar("offhand_charged_crossbow", ctx -> false); // 1.12.2 没有弩

        livingEntityVar("is_fishing", YSMBinding::isFishing);
        livingEntityVar("swinging", ctx -> ctx.entity().isSwingInProgress);
        livingEntityVar("swing_time", ctx -> ctx.entity().swingProgressInt);
        livingEntityVar("swinging_arm", ctx -> {
            if (ctx.entity() instanceof EntityPlayer) {
                return ((EntityPlayer) ctx.entity()).getPrimaryHand() == EnumHandSide.RIGHT ? 0 : 1;
            }
            return 0;
        });
        livingEntityVar("attack_time", ctx -> {
            if (ctx.entity() instanceof EntityPlayer) {
                return ((EntityPlayer) ctx.entity()).getCooledAttackStrength(ctx.animationEvent().getFrameTime());
            }
            return 0.0f;
        });
        playerEntityVar("texture_name", new TextureName());
        playerEntityVar("first_person_mod_hide", new FirstPersonModHide());

        playerEntityVar("has_left_shoulder_parrot", ctx -> hasShoulderParrot(ctx.entity(), true));
        playerEntityVar("has_right_shoulder_parrot", ctx -> hasShoulderParrot(ctx.entity(), false));

        playerEntityVar("left_shoulder_parrot_variant", ctx -> getShoulderParrotVariant(ctx.entity(), true));
        playerEntityVar("right_shoulder_parrot_variant", ctx -> getShoulderParrotVariant(ctx.entity(), false));

        playerEntityVar("attack_damage", ctx -> getAttributeValue(ctx.entity(), net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE));
        playerEntityVar("attack_speed", ctx -> getAttributeValue(ctx.entity(), net.minecraft.entity.SharedMonsterAttributes.ATTACK_SPEED));
        playerEntityVar("attack_knockback", ctx -> 0.0D); // 1.12.2 没有攻击击退属性

        playerEntityVar("movement_speed", ctx -> getAttributeValue(ctx.entity(), net.minecraft.entity.SharedMonsterAttributes.MOVEMENT_SPEED));
        playerEntityVar("knockback_resistance", ctx -> getAttributeValue(ctx.entity(), net.minecraft.entity.SharedMonsterAttributes.KNOCKBACK_RESISTANCE));
        playerEntityVar("luck", ctx -> 0.0D); // 1.12.2 没有幸运属性
        playerEntityVar("block_reach", ctx -> 4.5D);
        playerEntityVar("entity_reach", ctx -> 3.0D);
        playerEntityVar("swim_speed", ctx -> 1.0D);
        playerEntityVar("entity_gravity", ctx -> 0.08D);
        playerEntityVar("step_height_addition", ctx -> 0.0D);
        playerEntityVar("nametag_distance", ctx -> 64.0D);
        playerEntityVar("in_shield_block_cooldown", YSMBinding::isInShieldBlockCooldown);

        clientPlayerEntityVar("elytra_rot_x", ctx -> 0.0D); // 1.12.2 没有鞘翅旋转
        clientPlayerEntityVar("elytra_rot_y", ctx -> 0.0D);
        clientPlayerEntityVar("elytra_rot_z", ctx -> 0.0D);

        localPlayerEntityVar("hit_target_id", YSMBinding::getHitTargetId);
        localPlayerEntityVar("hit_target_type", YSMBinding::getHitTargetType);

        function("first_order", new FirstOrderFunction());
        function("second_order", new SecondOrderFunction());
        function("particle", new Particle(false));
        function("abs_particle", new Particle(true));

        function("perlin_noise", new PerlinNoise());

        function("play_sound", new SoundFunction.PlaySoundFunction());
        function("stop_sound", new SoundFunction.StopSoundFunction());
        function("stop_all_sounds", new SoundFunction.StopAllSoundsFunction());

        function("keyboard", new InputKeyDetectionFunction.Keyboard());
        function("mouse", new InputKeyDetectionFunction.Mouse());
        function(MolangEventDispatcher.SYNC, new Sync());
        function(MolangEventDispatcher.DEFER, new Defer());
        projectileEntityVar("projectile_owner", ctx -> ctx.createChild(ctx.entity().getThrower()));
        throwableProjectileEntityVar("throwable_item", YSMBinding::getThrowableItemId);
        fishHookEntityVar("hooked_in", YSMBinding::getHookedEntityType);
        fishHookEntityVar("is_biting", ctx -> {
            EntityFishHook hook = ctx.entity();
            return hook.caughtEntity != null;
        });
        abstractArrowEntityVar("on_ground_time", ctx -> ((ProjectileStateAccessor) ctx.entity()).getInGroundTime());
        abstractArrowEntityVar("in_ground", ctx -> ((ProjectileStateAccessor) ctx.entity()).isInGround());
        abstractArrowEntityVar("is_spectral_arrow", ctx -> ctx.entity() instanceof EntitySpectralArrow);
        abstractArrowEntityVar("shoot_item_id", ctx -> ((ProjectileStateAccessor) ctx.entity()).getOwnerItemId());
        // TODO: Compat removed - no 1.12.2 version (CuriosCompat)
//        CuriosCompat.registerCuriosItems(this);
    }

    private static double getAttributeValue(EntityPlayer player, net.minecraft.entity.ai.attributes.IAttribute attribute) {
        if (player.getEntityAttribute(attribute) != null) {
            return player.getEntityAttribute(attribute).getAttributeValue();
        }
        return 0.0D;
    }

    private static String getHitTargetId(IContext<EntityPlayerSP> context) {
        Minecraft mc = Minecraft.getMinecraft();
        RayTraceResult hitResult = mc.objectMouseOver;
        if (hitResult == null) {
            return StringPool.EMPTY;
        }
        if (hitResult.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getBlockPos();
            if (blockPos == null) {
                return StringPool.EMPTY;
            }
            net.minecraft.block.state.IBlockState blockState = mc.world.getBlockState(blockPos);
            ResourceLocation key = net.minecraft.block.Block.REGISTRY.getNameForObject(blockState.getBlock());
            if (key != null) {
                return key.toString();
            }
            return StringPool.EMPTY;
        }
        if (hitResult.typeOfHit == RayTraceResult.Type.ENTITY && hitResult.entityHit != null) {
            String entityName = EntityList.getEntityString(hitResult.entityHit);
            if (entityName != null) {
                return entityName;
            }
            return StringPool.EMPTY;
        }
        return StringPool.EMPTY;
    }

    private static String getHitTargetType(IContext<EntityPlayerSP> context) {
        Minecraft mc = Minecraft.getMinecraft();
        RayTraceResult hitResult = mc.objectMouseOver;
        if (hitResult == null) {
            return StringPool.EMPTY;
        }
        if (hitResult.typeOfHit == RayTraceResult.Type.BLOCK) {
            return "block";
        }
        if (hitResult.typeOfHit == RayTraceResult.Type.ENTITY) {
            return "entity";
        }
        return StringPool.EMPTY;
    }

    private static String getHookedEntityType(IContext<EntityFishHook> context) {
        Entity entity = context.entity().caughtEntity;
        if (entity != null) {
            String entityName = EntityList.getEntityString(entity);
            if (entityName != null) {
                return entityName;
            }
        }
        return StringPool.EMPTY;
    }

    private static String getThrowableItemId(IContext<EntityThrowable> context) {
        // 1.12.2 没有 getDefaultItem 方法，返回空
        return StringPool.EMPTY;
    }

    private static float getGroundSpeed2(IContext<Entity> context) {
        EntityFrameStateTracker<?> tracker = context.geoInstance().getPositionTracker();
        Vec3d vec3 = tracker.getPositionDelta();
        return (20.0f * MathHelper.sqrt((float) ((vec3.x * vec3.x) + (vec3.z * vec3.z)))) / tracker.getTimeDelta();
    }

    private static float getXxa(IContext<EntityLivingBase> context) {
        AnimatableEntity<?> animatableEntity = context.geoInstance();
        if (animatableEntity instanceof PlayerCapability) {
            PlayerCapability playerCapability = (PlayerCapability) animatableEntity;
            if (!playerCapability.isLocalPlayerModel()) {
                return playerCapability.getPositionTracker().getStrafeInput();
            }
        }
        return context.entity().moveStrafing;
    }

    private static float getYya(IContext<EntityLivingBase> context) {
        AnimatableEntity<?> animatableEntity = context.geoInstance();
        if (animatableEntity instanceof PlayerCapability) {
            PlayerCapability playerCapability = (PlayerCapability) animatableEntity;
            if (!playerCapability.isLocalPlayerModel()) {
                return playerCapability.getPositionTracker().getVerticalInput();
            }
        }
        return context.entity().moveVertical;
    }

    private static float getZza(IContext<EntityLivingBase> context) {
        AnimatableEntity<?> animatableEntity = context.geoInstance();
        if (animatableEntity instanceof PlayerCapability) {
            PlayerCapability playerCapability = (PlayerCapability) animatableEntity;
            if (!playerCapability.isLocalPlayerModel()) {
                return playerCapability.getPositionTracker().getForwardInput();
            }
        }
        return context.entity().moveForward;
    }

    private static boolean isInShieldBlockCooldown(IContext<EntityPlayer> context) {
        AnimatableEntity<?> animatableEntity = context.geoInstance();
        if (animatableEntity instanceof PlayerCapability) {
            return ((PlayerCapability) animatableEntity).getPositionTracker().isShieldBlocking();
        }
        return false;
    }

    private static boolean isFishing(IContext<EntityLivingBase> context) {
        EntityLivingBase livingEntity = context.entity();
        if (livingEntity instanceof EntityPlayer) {
            return ((EntityPlayer) livingEntity).fishEntity != null;
        }
        return false;
    }

    private static String getEntityTypeName(IContext<EntityLivingBase> context) {
        EntityLivingBase livingEntity = context.entity();
        if (livingEntity instanceof EntityPlayer) {
            return "player";
        }
        String entityName = EntityList.getEntityString(livingEntity);
        if (entityName == null) {
            return StringPool.EMPTY;
        }
        return entityName;
    }

    private static Object getFoodLevel(IContext<EntityLivingBase> context) {
        AnimatableEntity<?> animatableEntity = context.geoInstance();
        if (animatableEntity instanceof PlayerCapability) {
            PlayerCapability playerCapability = (PlayerCapability) animatableEntity;
            if (!playerCapability.isLocalPlayerModel()) {
                return Integer.valueOf(playerCapability.getPositionTracker().getFoodLevel());
            }
        }
        EntityLivingBase livingEntity = context.entity();
        if (livingEntity instanceof EntityPlayer) {
            return Integer.valueOf(((EntityPlayer) livingEntity).getFoodStats().getFoodLevel());
        }
        return 20;
    }

    private static boolean isCloseEyes(AnimationEvent<?> event, EntityLivingBase livingEntity) {
        float blinkPhase = (event.getCurrentTick() + (Math.abs(livingEntity.getUniqueID().getLeastSignificantBits()) % 10)) % 90.0f;
        return livingEntity.isPlayerSleeping() || (85.0f < blinkPhase && blinkPhase < 90.0f);
    }

    private static boolean hasEquipment(EntityLivingBase livingEntity, EntityEquipmentSlot equipmentSlot) {
        return !livingEntity.getItemStackFromSlot(equipmentSlot).isEmpty();
    }

    private static int getWeather(WorldClient clientLevel) {
        if (clientLevel.isThundering()) {
            return 2;
        }
        if (clientLevel.isRaining()) {
            return 1;
        }
        return 0;
    }

    @Deprecated
    private static String getBiomeCategory(Entity entity) {
        Biome biome = entity.world.getBiome(entity.getPosition());
        return biome.getBiomeName();
    }

    private static Object dumpMods(IContext<?> context) {
        if (!context.isDebugMode()) {
            return null;
        }
        Loader.instance().getModList().stream().sorted(Comparator.comparing(mod -> mod.getName())).forEach(mod -> {
            context.logWarningComponent(new TextComponentString("Mod: display " + mod.getName() + "  id " + mod.getModId()));
        });
        return null;
    }

    private static Object dumpEffects(IContext<Entity> context) {
        Collection<PotionEffect> activeEffects;
        if (!context.isDebugMode()) {
            return null;
        }
        if (context.entity() instanceof EntityTippedArrow) {
            // 1.12.2 EntityTippedArrow 没有 getPotionEffects() 方法
            // 使用 PotionUtils 获取药水效果
            // 1.12.2 EntityTippedArrow stores potion data in NBT
            EntityTippedArrow arrow = (EntityTippedArrow) context.entity();
            activeEffects = net.minecraft.potion.PotionUtils.getEffectsFromTag(arrow.getEntityData());
        } else if (context.entity() instanceof EntityLivingBase) {
            activeEffects = ((EntityLivingBase) context.entity()).getActivePotionEffects();
        } else {
            return null;
        }
        for (PotionEffect mobEffectInstance : activeEffects) {
            Potion potion = mobEffectInstance.getPotion();
            ResourceLocation key = Potion.REGISTRY.getNameForObject(potion);
            context.logWarningComponent(new TextComponentString("Effect: display " + potion.getName() + "  name " + (key != null ? key.toString() : "unknown") + "  lv=" + (mobEffectInstance.getAmplifier() + 1)));
        }
        return null;
    }

    private static Object dumpBiome(IContext<Entity> context) {
        if (!context.isDebugMode()) {
            return null;
        }
        Biome biome = context.entity().world.getBiome(context.entity().getPosition());
        context.logWarningComponent(new TextComponentString("Name " + biome.getBiomeName()));
        return null;
    }

    private static boolean isOpenAir(Entity entity) {
        BlockPos blockPos = entity.getPosition();
        return entity.world.canSeeSky(blockPos) && entity.world.getHeight(blockPos).getY() <= blockPos.getY();
    }

    public static String getShoulderParrotVariant(EntityPlayer player, boolean leftShoulder) {
        NBTTagCompound shoulderEntity = leftShoulder ? player.getLeftShoulderEntity() : player.getRightShoulderEntity();
        if (shoulderEntity.isEmpty()) {
            return "empty";
        }
        String entityId = shoulderEntity.getString("id");
        if ("minecraft:parrot".equals(entityId)) {
            int variant = shoulderEntity.getByte("Variant") & 0xFF;
            switch (variant) {
                case 0: return "red_blue";
                case 1: return "blue";
                case 2: return "green";
                case 3: return "yellow_blue";
                case 4: return "grey";
                default: return "unknown";
            }
        }
        return "empty";
    }

    private static boolean hasShoulderParrot(EntityPlayer player, boolean leftShoulder) {
        NBTTagCompound shoulderEntity = leftShoulder ? player.getLeftShoulderEntity() : player.getRightShoulderEntity();
        return !shoulderEntity.isEmpty();
    }
}
