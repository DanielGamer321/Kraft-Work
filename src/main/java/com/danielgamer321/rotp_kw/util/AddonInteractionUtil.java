package com.danielgamer321.rotp_kw.util;

import com.danielgamer321.rotp_kw.RotpKraftWorkAddon;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = RotpKraftWorkAddon.MOD_ID)
public class AddonInteractionUtil {
    private static final ResourceLocation SCALPEL = new ResourceLocation("rotp_metallica", "scalpel");
    private static final ResourceLocation EMPEROR = new ResourceLocation("rotp_zemperor", "emperor");
    private static final ResourceLocation CREAM_STARTER = new ResourceLocation("rotp_zcs", "cream_starter");
    private static final ResourceLocation CTR_MASK = new ResourceLocation("rotp_ctr", "catch_the_rainbow_mask_item");
    private static final ResourceLocation GOOFY_GOOBER = new ResourceLocation("rotp_zthm", "stand_gloves");
    public static boolean isScalpel(ItemStack item) {
        return SCALPEL.equals(item.getItem().getRegistryName());
    }

    public static boolean isStandItem(ItemStack item) {
        return EMPEROR.equals(item.getItem().getRegistryName()) ||
                CREAM_STARTER.equals(item.getItem().getRegistryName()) ||
                CTR_MASK.equals(item.getItem().getRegistryName()) ||
                GOOFY_GOOBER.equals(item.getItem().getRegistryName());
    }
}
