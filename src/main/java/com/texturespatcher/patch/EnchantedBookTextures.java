package com.texturespatcher.patch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// enchanted books get an icon that matches the only enchantment they store

public final class EnchantedBookTextures {

    private static final Logger LOG = LogManager.getLogger("TexturesPatcher");

    private static final String PREFIX = "book_enchanted_";

    // unlocalized name of the enchantment -> texture name under textures/items
    private static final Map<String, String> TEXTURES = new LinkedHashMap<String, String>();

    static {
        TEXTURES.put("enchantment.waterWorker", "aqua_affinity");
        TEXTURES.put("enchantment.protect.explosion", "blast_protection");
        TEXTURES.put("enchantment.digging", "efficiency");
        TEXTURES.put("enchantment.protect.fall", "feather_falling");
        TEXTURES.put("enchantment.fire", "fire_aspect");
        TEXTURES.put("enchantment.protect.fire", "fire_protection");
        TEXTURES.put("enchantment.arrowFire", "flame");
        TEXTURES.put("enchantment.arrowInfinite", "infinity");
        TEXTURES.put("enchantment.knockback", "knockback");
        TEXTURES.put("enchantment.lootBonus", "looting");
        TEXTURES.put("enchantment.lootBonusFishing", "luck_of_the_sea");
        TEXTURES.put("enchantment.fishingSpeed", "lure");
        TEXTURES.put("enchantment.arrowDamage", "power");
        TEXTURES.put("enchantment.protect.projectile", "projectile_protection");
        TEXTURES.put("enchantment.protect.all", "protection");
        TEXTURES.put("enchantment.arrowKnockback", "punch");
        TEXTURES.put("enchantment.oxygen", "respiration");
        TEXTURES.put("enchantment.damage.all", "sharpness");
        TEXTURES.put("enchantment.untouching", "silk_touch");
        TEXTURES.put("enchantment.damage.undead", "smite");
        TEXTURES.put("enchantment.thorns", "thorns");
        TEXTURES.put("enchantment.durability", "unbreaking");
        TEXTURES.put("enchantment.damage.arthropods", "bane_of_arthropods");
        TEXTURES.put("enchantment.lootBonusDigger", "fortune");
    }

    private static final Map<String, IIcon> ICONS = new HashMap<String, IIcon>();

    private static boolean reported;

    private EnchantedBookTextures() {}

    // invoked by mixin at the end of {@code Item#registerIcons}, only for the enchanted book
    public static void onRegisterIcons(Item item, IIconRegister register) {
        if (!(item instanceof ItemEnchantedBook) || register == null) {
            return;
        }
        ICONS.clear();
        if (!PatchConditions.shouldPatchEnchantedBookTextures()) {
            if (reported) {
                reported = false;
                LOG.info("enchanted book texture fix is turned off");
            }
            return;
        }

        List<String> missing = new ArrayList<String>();
        for (Map.Entry<String, String> entry : TEXTURES.entrySet()) {
            String name = entry.getValue();
            IIcon icon = register(register, name);
            if (icon != null) {
                ICONS.put(entry.getKey(), icon);
            } else if (!missing.contains(name)) {
                missing.add(name);
            }
        }

        if (ICONS.isEmpty()) {
            LOG.warn("enableSeparateEnchantedBookTextures is claimed, but no enchanted book texture was found, fix turned off");
            return;
        }
        if (!reported) {
            reported = true;
            LOG.info("Enchanted book texture fix turned on: {} icons registered", ICONS.size());
        }
        if (!missing.isEmpty()) {
            LOG.warn("Missing enchanted book textures, they keep the default icon: {}", missing);
        }
    }

    // null means "keep the default enchanted book icon"
    public static IIcon iconForStack(ItemStack stack) {
        if (ICONS.isEmpty() || stack == null) {
            return null;
        }
        Item item = stack.getItem();
        if (!(item instanceof ItemEnchantedBook)) {
            return null;
        }
        try {
            // a book that stores more than one enchantment keeps the default icon
            NBTTagList stored = ((ItemEnchantedBook) item).func_92110_g(stack);
            if (stored == null || stored.tagCount() != 1) {
                return null;
            }
            NBTTagCompound tag = stored.getCompoundTagAt(0);
            int id = tag.getShort("id") & 0xFFFF;
            Enchantment[] all = Enchantment.enchantmentsList;
            if (id >= all.length) {
                return null;
            }
            Enchantment enchantment = all[id];
            if (enchantment == null) {
                return null;
            }
            return ICONS.get(enchantment.getName());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static IIcon register(IIconRegister register, String name) {
        try {
            String fileName = PREFIX + name;
            ResourceLocation texture = new ResourceLocation("minecraft", "textures/items/" + fileName + ".png");
            if (!PatchConditions.isTextureAvailable(texture)) {
                return null;
            }
            return register.registerIcon("minecraft:" + fileName);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
