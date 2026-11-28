package com.texturespatcher.patch;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// blocks whose inventory icon differs from every face they show in the world

public final class SpecialBlockInventoryTextures {

    // Galacticraft moon cheese block: the block itself uses cheese_1/2/3, this one is the inventory icon
    public static final ResourceLocation CHEESE_BLOCK = new ResourceLocation(
        "galacticraftmoon",
        "textures/blocks/cheese_block.png");

    public static final String CHEESE_ICON_NAME = "galacticraftmoon:cheese_block";

    private static final Logger LOG = LogManager.getLogger("TexturesPatcher");

    private static Block cheeseBlock;
    private static IIcon cheeseIcon;
    private static boolean reported;
    private static boolean flattenTarget;
    private static boolean flattenReported;

    private SpecialBlockInventoryTextures() {}

    // invoked by mixin at the end of {@code BlockCheese#registerBlockIcons}
    public static void onRegisterCheeseIcons(IIconRegister register, Block block) {
        boolean wasPatched = cheeseIcon != null;
        cheeseBlock = null;
        cheeseIcon = null;

        boolean shouldPatch;
        try {
            shouldPatch = PatchConditions.shouldPatchSpecialBlockInventoryTextures();
        } catch (Throwable t) {
            LOG.warn("ResourcePack status error, not gonna fix special block inventory icons!", t);
            return;
        }

        if (!shouldPatch) {
            if (wasPatched) {
                LOG.info("special block inventory texture fix is turned off");
            }
            return;
        }
        if (register == null) {
            return;
        }
        if (!PatchConditions.isTextureAvailable(CHEESE_BLOCK)) {
            LOG.warn("enableSpecialBlockInventoryTextures is claimed, but cheese_block.png is not existed. fix turned off");
            return;
        }

        IIcon icon;
        try {
            icon = register.registerIcon(CHEESE_ICON_NAME);
        } catch (RuntimeException e) {
            LOG.warn("Failed to register the inventory icon of the cheese block", e);
            return;
        }
        if (icon == null) {
            return;
        }

        cheeseBlock = block;
        cheeseIcon = icon;
        if (!wasPatched) {
            LOG.info("Special block inventory texture fix turned on: cheese block");
        }
    }

    // null means "keep the original icon"
    public static IIcon iconFor(Block block) {
        IIcon icon = cheeseIcon;
        if (icon == null || block == null || block != cheeseBlock) {
            return null;
        }
        return icon;
    }

    // block items render as a 3D cube in the GUI, so the icon has to be picked before that happens
    public static IIcon iconForStack(ItemStack stack) {
        IIcon icon = cheeseIcon;
        if (icon == null || !isCheeseStack(stack)) {
            return null;
        }
        return icon;
    }

    // called at the head of every item render that is not part of a GUI
    public static void markRenderTarget(ItemStack stack) {
        flattenTarget = isCheeseStack(stack);
    }

    // the 3D branch of the item renderers builds a cube out of the six block faces,
    // reporting false sends vanilla to its own flat icon path instead
    public static boolean renderItemIn3d(int renderType) {
        if (flattenTarget) {
            reportFlatDrawn();
            return false;
        }
        return RenderBlocks.renderItemIn3d(renderType);
    }

    private static boolean isCheeseStack(ItemStack stack) {
        Block block = cheeseBlock;
        if (block == null || stack == null || stack.getItem() == null) {
            return false;
        }
        return Block.getBlockFromItem(stack.getItem()) == block;
    }

    public static void reportDrawn() {
        if (reported) {
            return;
        }
        reported = true;
        LOG.info("Special block inventory icon is being drawn for the cheese block");
    }

    public static void reportFlatDrawn() {
        if (flattenReported) {
            return;
        }
        flattenReported = true;
        LOG.info("Special block is drawn as a flat icon when held and when dropped");
    }
}
