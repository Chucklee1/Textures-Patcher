package com.texturespatcher.mixin;

import net.minecraft.item.ItemBlock;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.texturespatcher.patch.SpecialBlockInventoryTextures;

@Mixin(ItemBlock.class)
public class MixinItemBlock {

    @Inject(method = "getIconFromDamage", at = @At("HEAD"), cancellable = true)
    private void texturespatcher$specialBlockInventoryIcon(int damage, CallbackInfoReturnable<IIcon> cir) {
        IIcon icon = SpecialBlockInventoryTextures.iconFor(((ItemBlock) (Object) this).field_150939_a);
        if (icon != null) {
            cir.setReturnValue(icon);
        }
    }
}
