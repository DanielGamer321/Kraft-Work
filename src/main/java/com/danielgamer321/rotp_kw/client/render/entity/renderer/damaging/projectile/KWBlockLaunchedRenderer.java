package com.danielgamer321.rotp_kw.client.render.entity.renderer.damaging.projectile;

import com.danielgamer321.rotp_kw.entity.damaging.projectile.KWBlockLaunchedEntity;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.ForgeHooksClient;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public class KWBlockLaunchedRenderer extends EntityRenderer<KWBlockLaunchedEntity> {

    public KWBlockLaunchedRenderer(EntityRendererManager renderManager) {
        super(renderManager);
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(KWBlockLaunchedEntity blockEntity, float entityYaw, float partialTicks, MatrixStack matrixStack, IRenderTypeBuffer buffer, int packedLight) {
        Item item = blockEntity.getItem().getItem();
        if (item instanceof BlockItem) {
            BlockItem block = (BlockItem) item;
            BlockState blockstate = block.getBlock().defaultBlockState();
            if (blockstate.getRenderShape() == BlockRenderType.MODEL) {
                World world = blockEntity.level;
                if (blockstate != world.getBlockState(blockEntity.blockPosition()) && blockstate.getRenderShape() != BlockRenderType.INVISIBLE) {
                    matrixStack.pushPose();
                    BlockPos blockpos = new BlockPos(blockEntity.getX(), blockEntity.getBoundingBox().maxY, blockEntity.getZ());
                    matrixStack.translate(-0.5D, 0.0D, -0.5D);
                    BlockRendererDispatcher blockrendererdispatcher = Minecraft.getInstance().getBlockRenderer();
                    for (net.minecraft.client.renderer.RenderType type : net.minecraft.client.renderer.RenderType.chunkBufferLayers()) {
                        if (RenderTypeLookup.canRenderInLayer(blockstate, type)) {
                            ForgeHooksClient.setRenderLayer(type);
                            blockrendererdispatcher.getModelRenderer().tesselateBlock(world, blockrendererdispatcher.getBlockModel(blockstate), blockstate, blockpos, matrixStack, buffer.getBuffer(type), false, new Random(), blockstate.getSeed(blockEntity.getStartPos()), OverlayTexture.NO_OVERLAY);
                        }
                    }
                    ForgeHooksClient.setRenderLayer(null);
                    matrixStack.popPose();
                    super.render(blockEntity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
                }
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(KWBlockLaunchedEntity p_110775_1_) {
        return AtlasTexture.LOCATION_BLOCKS;
    }
}
