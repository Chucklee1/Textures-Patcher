package com.texturespatcher.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.texturespatcher.patch.SpecialBlockInventoryTextures;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer {

    // this overload is added by Forge, it is not part of the searge mappings
    @Inject(
        method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void texturespatcher$drawFlatEquippedBlock(EntityLivingBase entity, ItemStack stack, int pass,
        ItemRenderType type, CallbackInfo ci) {
        IIcon icon = SpecialBlockInventoryTextures.iconForStack(stack);
        if (icon == null) {
            return;
        }

        SpecialBlockInventoryTextures.reportFlatDrawn();

        TextureManager textureManager = Minecraft.getMinecraft()
            .getTextureManager();
        Tessellator tessellator = Tessellator.instance;

        GL11.glPushMatrix();
        textureManager.bindTexture(textureManager.getResourceLocation(stack.getItemSpriteNumber()));
        TextureUtil.func_152777_a(false, false, 1.0F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glTranslatef(0.0F, -0.3F, 0.0F);
        GL11.glScalef(1.5F, 1.5F, 1.5F);
        GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
        ItemRenderer.renderItemIn2D(
            tessellator,
            icon.getMaxU(),
            icon.getMinV(),
            icon.getMinU(),
            icon.getMaxV(),
            icon.getIconWidth(),
            icon.getIconHeight(),
            0.0625F);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        TextureUtil.func_147945_b();
        GL11.glPopMatrix();

        ci.cancel();
    }
}
