package com.danielgamer321.rotp_kw.mixin;

import com.danielgamer321.rotp_kw.entity.KWBlockEntity;

import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(FallingBlock.class)
public class FallingBlockMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void lockedFallingBlock(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand, CallbackInfo ci) {
        if (!worldIn.getEntitiesOfClass(KWBlockEntity.class, new AxisAlignedBB(Vector3d.atCenterOf(pos),
                Vector3d.atCenterOf(pos))).isEmpty()) {
            ci.cancel();
        }
    }

    @Inject(method = "animateTick", at = @At("HEAD"), cancellable = true)
    public void stopParticles(BlockState state, World worldIn, BlockPos pos, Random rand, CallbackInfo ci) {
        if (!worldIn.getEntitiesOfClass(KWBlockEntity.class, new AxisAlignedBB(Vector3d.atCenterOf(pos),
                Vector3d.atCenterOf(pos))).isEmpty()) {
            ci.cancel();
        }
    }
}
