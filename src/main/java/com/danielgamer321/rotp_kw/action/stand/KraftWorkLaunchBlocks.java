package com.danielgamer321.rotp_kw.action.stand;

import com.danielgamer321.rotp_kw.entity.damaging.projectile.KWBlockLaunchedEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import static com.danielgamer321.rotp_kw.power.impl.stand.type.KraftWorkStandType.*;

public class KraftWorkLaunchBlocks extends StandAction {
    public KraftWorkLaunchBlocks(StandAction.Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (user.hasEffect(ModStatusEffects.IMMOBILIZE.get())) {
            return ActionConditionResult.NEGATIVE;
        }
        ItemStack itemToShoot = user.getOffhandItem();
        if (itemToShoot == null || itemToShoot.isEmpty() || !(itemToShoot.getItem() instanceof BlockItem)) {
            return conditionMessage("block_offhand");
        }
        Block block = ((BlockItem) itemToShoot.getItem()).getBlock();
        BlockState blockState = block.defaultBlockState();
        if (block.getBlock().getShape(blockState, user.level, user.blockPosition(), ISelectionContext.empty()) != VoxelShapes.block() &&
                !(block instanceof SlabBlock || block instanceof StairsBlock)) {
            return ActionConditionResult.NEGATIVE;
        }
        PlayerEntity player = (PlayerEntity) user;
        if (player.getCooldowns().isOnCooldown(itemToShoot.getItem())) {
            return conditionMessage("item_cooldown");
        }
        return super.checkSpecificConditions(user, power, target);
    }

    @Override
    protected void perform(World world, LivingEntity user, IStandPower power, ActionTarget target) {
        if (!world.isClientSide()) {
            Vector3d userView = user.getViewVector(1.0F);
            ItemStack item = user.getOffhandItem();
            String lock_id = String.valueOf(user.getUUID());
            int blocksToThrow = Math.min(item.getCount(), 9);
            IStandPower.getStandPowerOptional(user).ifPresent(stand -> {
                stand.consumeStamina(5);
            });
            for (int i = 0; i < blocksToThrow; i++) {
                KWBlockLaunchedEntity blockLaunched = new KWBlockLaunchedEntity(user, world);
                blockLaunched.setItem(item);
                Vector3d vec = new Vector3d(blockLaunched.getX() + userView.x * 0.5D, user.getY(0.5D) + 0.5D, blockLaunched.getZ() + userView.z * 0.5D);
                blockLaunched.setStartPos(new BlockPos(vec));
                blockLaunched.setPos(vec.x, vec.y, vec.z);
//                blockLaunched.shootFromRotation(user, i < 3 ? 0.5F : i < 6 ? 1.5F : 2F, i == 0 || i == 3 || i == 6 ? 1.0F : 32.0F);
                blockLaunched.shootFromRotation(user, user.xRot, i == 1 ? user.yRot + 45F : i == 2 ? user.yRot - 45F : user.yRot, 0, i < 3 ? 0.5F : i < 6 ? 1.5F : 2F, i <= 3 || i == 6 ? 1.0F : 32.0F);
                blockLaunched.setOwner(user);
                TagServerSide(blockLaunched, lock_id, true);
                world.addFreshEntity(blockLaunched);
                setCanUpdateServerSide(blockLaunched, false);
                setPositionLockingServerSide(blockLaunched, true);
                if (user instanceof PlayerEntity) {
                    ((PlayerEntity)user).getCooldowns().addCooldown(item.getItem(), 3);
                }
            }
            if (!(user instanceof PlayerEntity && ((PlayerEntity)user).abilities.instabuild)) {
                item.shrink(blocksToThrow);
            }
        }
    }

    @Override
    public String getTranslationKey(IStandPower power, ActionTarget target) {
        String key = super.getTranslationKey(power, target);
        if (plural(power)) {
            key += ".plural";
        }
        return key;
    }

    private boolean plural(IStandPower power) {
        LivingEntity user = power.getUser();
        if (user != null) {
            ItemStack itemToShoot = user.getOffhandItem();
            if (itemToShoot == null || itemToShoot.isEmpty() || !(itemToShoot.getItem() instanceof BlockItem)) {
                return itemToShoot.getCount() > 1;
            }
        }
        return false;
    }
}
