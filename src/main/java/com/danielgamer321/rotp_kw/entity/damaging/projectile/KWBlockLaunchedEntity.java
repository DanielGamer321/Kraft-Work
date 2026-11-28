package com.danielgamer321.rotp_kw.entity.damaging.projectile;

import com.danielgamer321.rotp_kw.entity.KWBlockEntity;
import com.danielgamer321.rotp_kw.init.InitEntities;
import com.danielgamer321.rotp_kw.power.impl.stand.type.KraftWorkStandType;
import com.github.standobyte.jojo.entity.itemprojectile.ItemProjectileEntity;

import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.*;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.Util;
import net.minecraft.util.math.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class KWBlockLaunchedEntity extends ItemProjectileEntity {
    private static final DataParameter<ItemStack> ITEM = EntityDataManager.defineId(KWBlockLaunchedEntity.class, DataSerializers.ITEM_STACK);
    protected static final DataParameter<BlockPos> DATA_START_POS = EntityDataManager.defineId(KWBlockLaunchedEntity.class, DataSerializers.BLOCK_POS);
    private int lpFlightTicks = 4;

    public KWBlockLaunchedEntity(LivingEntity shooter, World world) {
        super(InitEntities.KW_ITEM.get(), shooter, world);
    }

    public KWBlockLaunchedEntity(EntityType<? extends KWBlockLaunchedEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ITEM, ItemStack.EMPTY);
        entityData.define(DATA_START_POS, BlockPos.ZERO);
    }

    @Override
    public void tick() {
        if (lpFlightTicks > 0) {
            lpFlightTicks--;
        }
        else {
            Item item = entityData.get(ITEM).getItem();
            if (item instanceof BlockItem) {
                BlockState state = level.getBlockState(blockPosition());
                placeBlock(item, state, blockPosition());
            }
        }
        super.tick();
    }
    
    @Override
    protected void onHit(RayTraceResult rayTraceResult) {
        if (!level.isClientSide()) {
            Item item = entityData.get(ITEM).getItem();
            BlockPos blockpos = new BlockPos(0, 0, 0);
            switch (rayTraceResult.getType()) {
                case BLOCK:
                    BlockRayTraceResult blockraytraceresult = (BlockRayTraceResult)rayTraceResult;
                    blockpos = blockraytraceresult.getBlockPos();
                    break;
                case ENTITY:
                    EntityRayTraceResult entityraytraceresult = (EntityRayTraceResult)rayTraceResult;
                    blockpos = entityraytraceresult.getEntity().blockPosition();
                    break;
            }
            if (item instanceof BlockItem) {
                BlockState state = level.getBlockState(blockpos);
                placeBlock(item, state, blockpos);
            }
        }
    }

    @Override
    public void canUpdate(boolean canUpdate) {
        if (canUpdate) {
            super.canUpdate(canUpdate);
        }
    }

    private void placeBlock(Item item, BlockState state, BlockPos pos) {
        if (FallingBlock.isFree(state)) {
            BlockItem block = (BlockItem) item;
            level.destroyBlock(pos, true);
            level.setBlock(pos, block.getBlock().defaultBlockState(), 11);
            level.getEntitiesOfClass(KWBlockEntity.class,
                    new AxisAlignedBB(Vector3d.atCenterOf(pos), Vector3d.atCenterOf(pos))).forEach(Entity::remove);
            KWBlockEntity lockedPosition = new KWBlockEntity(level, pos, block.getBlock().defaultBlockState());
            lockedPosition.setLockedPosition((LivingEntity) getOwner());
            level.addFreshEntity(lockedPosition);
            remove();
        }
        else {
            dropItem(item, 0, pos);
            remove();
        }
    }

    private void dropItem(IItemProvider item, float p_70099_2_, BlockPos blockpos) {
        ItemEntity itementity = new ItemEntity(this.level, blockpos.getX(), blockpos.getY() + (double)p_70099_2_, blockpos.getZ(), new ItemStack(item));
        itementity.setDefaultPickUpDelay();
        this.level.addFreshEntity(itementity);
    }

    public void setStartPos(BlockPos pos) {
        this.entityData.set(DATA_START_POS, pos);
    }

    @OnlyIn(Dist.CLIENT)
    public BlockPos getStartPos() {
        return this.entityData.get(DATA_START_POS);
    }

    public void setItem(ItemStack itemStack) {
        this.getEntityData().set(ITEM, Util.make(itemStack.copy(), (stack) -> {
            stack.setCount(1);
        }));
    }

    public ItemStack getItem() {
        return entityData.get(ITEM);
    }

    @Override
    protected ItemStack getPickupItem() {
        return entityData.get(ITEM);
    }

    @Override
    public void playerTouch(PlayerEntity pEntity) {
        if (!this.level.isClientSide && (this.inGround || this.isNoPhysics()) && this.shakeTime <= 0) {
            boolean flag = this.pickup == PickupStatus.ALLOWED || this.pickup == PickupStatus.CREATIVE_ONLY && pEntity.abilities.instabuild || this.isNoPhysics() && this.getOwner().getUUID() == pEntity.getUUID();
            if (this.pickup == PickupStatus.ALLOWED && !pEntity.inventory.add(this.getPickupItem())) {
                flag = false;
            }
            if (flag) {
                pEntity.take(this, 1);
                this.remove();
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        ItemStack itemstack = this.entityData.get(ITEM);
        if (!itemstack.isEmpty()) {
            nbt.put("Item", itemstack.save(new CompoundNBT()));
        }
        nbt.putInt("lpTicks", lpFlightTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        ItemStack itemstack = ItemStack.of(nbt.getCompound("Item"));
        this.setItem(itemstack);
        lpFlightTicks = nbt.getInt("lpTicks");
    }

    @Override
    public void writeSpawnData(PacketBuffer buffer) {
        super.writeSpawnData(buffer);
        buffer.writeVarInt(lpFlightTicks);
    }

    @Override
    public void readSpawnData(PacketBuffer additionalData) {
        super.readSpawnData(additionalData);
        lpFlightTicks = additionalData.readVarInt();
    }
}
