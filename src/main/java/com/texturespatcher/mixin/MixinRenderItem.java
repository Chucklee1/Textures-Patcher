package com.texturespatcher.mixin;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.texturespatcher.patch.SpecialBlockInventoryTextures;

@Mixin(RenderItem.class)
public class MixinRenderItem {

    private static final String DROPPED_ITEM = "doRender(Lnet/minecraft/entity/item/EntityItem;DDDFF)V";

    // dropped items are rendered as a spinning cube, force them onto the flat icon path
    @Inject(method = DROPPED_ITEM, at = @At("HEAD"))
    private void texturespatcher$markDroppedStack(EntityItem entity, double x, double y, double z, float yaw,
        float partialTicks, CallbackInfo ci) {
        SpecialBlockInventoryTextures.markRenderTarget(entity == null ? null : entity.getEntityItem());
    }

    @Redirect(
        method = DROPPED_ITEM,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderItemIn3d(I)Z"))
    private static boolean texturespatcher$flatDroppedBlock(int renderType) {
        return SpecialBlockInventoryTextures.renderItemIn3d(renderType);
    }

    // block items take the 3D cube path in the GUI, which never asks the item for its icon
    @Inject(method = "renderItemAndEffectIntoGUI", at = @At("HEAD"), cancellable = true)
    private void texturespatcher$specialBlockInventoryIcon(FontRenderer font, TextureManager texManager, ItemStack stack,
        int x, int y, CallbackInfo ci) {
        if (texManager == null) {
            return;
        }
        IIcon icon = SpecialBlockInventoryTextures.iconForStack(stack);
        if (icon == null) {
            return;
        }

        RenderItem self = (RenderItem) (Object) this;
        SpecialBlockInventoryTextures.reportDrawn();
        self.zLevel += 50.0F;
        try {
            draw(self, texManager, stack, x, y, icon);
        } finally {
            self.zLevel -= 50.0F;
        }
        ci.cancel();
    }

    // some GUIs (NEI panels and friends) call the icon-only overload directly
    @Inject(
        method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;II)V",
        at = @At("HEAD"),
        cancellable = true)
    private void texturespatcher$specialBlockInventoryIconFlat(FontRenderer font, TextureManager texManager,
        ItemStack stack, int x, int y, CallbackInfo ci) {
        if (texManager == null) {
            return;
        }
        IIcon icon = SpecialBlockInventoryTextures.iconForStack(stack);
        if (icon == null) {
            return;
        }

        RenderItem self = (RenderItem) (Object) this;
        SpecialBlockInventoryTextures.reportDrawn();
        draw(self, texManager, stack, x, y, icon);
        ci.cancel();
    }

    private static void draw(RenderItem self, TextureManager texManager, ItemStack stack, int x, int y, IIcon icon) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        texManager.bindTexture(TextureMap.locationBlocksTexture);

        if (self.renderWithColor) {
            int color = stack.getItem().getColorFromItemStack(stack, 0);
            GL11.glColor4f(
                (float) (color >> 16 & 255) / 255.0F,
                (float) (color >> 8 & 255) / 255.0F,
                (float) (color & 255) / 255.0F,
                1.0F);
        }

        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);

        self.renderIcon(x, y, icon, 16, 16);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_CULL_FACE);
    }
}
