package com.danielgamer321.rotp_kw.mixin;

import com.danielgamer321.rotp_kw.init.InitEffects;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreeperEntity.class)
public abstract class CreeperEntityMixin extends LivingEntity {

    protected CreeperEntityMixin(EntityType<? extends LivingEntity> p_i48577_1_, World p_i48577_2_) {
        super(p_i48577_1_, p_i48577_2_);
    }

    @Inject(method = "spawnLingeringCloud", at = @At("HEAD"), cancellable = true)
    public void removeLockedEffects(CallbackInfo ci) {
        if (InitEffects.isLocked(this)) {
            this.removeEffect(InitEffects.LOCKED_MAIN_HAND.get());
            this.removeEffect(InitEffects.LOCKED_OFF_HAND.get());
            this.removeEffect(InitEffects.LOCKED_HELMET.get());
            this.removeEffect(InitEffects.LOCKED_CHESTPLATE.get());
            this.removeEffect(InitEffects.LOCKED_LEGGINGS.get());
            this.removeEffect(InitEffects.LOCKED_POSITION.get());
            this.removeEffect(InitEffects.TRANSPORT_LOCKED.get());
            this.removeEffect(InitEffects.FULL_TRANSPORT_LOCKED.get());
        }
    }
}
