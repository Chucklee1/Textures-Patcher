package com.texturespatcher.mixin;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.texturespatcher.patch.SpecialBlockInventoryTextures;

@Mixin(targets = "micdoodle8.mods.galacticraft.core.blocks.BlockCheese")
public class MixinBlockCheese {

    @Inject(method = "registerBlockIcons", at = @At("TAIL"))
    private void texturespatcher$registerInventoryIcon(IIconRegister register, CallbackInfo ci) {
        SpecialBlockInventoryTextures.onRegisterCheeseIcons(register, (Block) (Object) this);
    }
}
