package net.mattwhyy.itemcooldowns.features.cooldown;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.potion.PotionType;

public final class ItemFingerprint {
    private final Material material;
    private final PotionType potion;
    private final Integer cmd;
    private final NamespacedKey itemModel;
    private final Integer damage;
    private final String name;
    private final String enchants;

    private ItemFingerprint(
            Material material,
            PotionType potion,
            Integer cmd,
            NamespacedKey itemModel,
            Integer damage,
            String name,
            String enchants) {
        this.material = material;
        this.potion = potion;
        this.cmd = cmd;
        this.itemModel = itemModel;
        this.damage = damage;
        this.name = name;
        this.enchants = enchants;
    }

    public static ItemFingerprint of(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        ItemMeta meta = stack.getItemMeta();
        PotionType potion = null;
        Integer cmd = null;
        NamespacedKey model = null;
        Integer damage = null;
        String name = null;
        if (meta instanceof PotionMeta potionMeta && potionMeta.hasBasePotionType()) {
            potion = potionMeta.getBasePotionType();
        }
        if (meta != null) {
            cmd = readCmd(meta);
            if (meta.hasItemModel()) {
                model = meta.getItemModel();
            }
            if (damageable(stack.getType()) && meta instanceof Damageable durability) {
                damage = durability.hasDamage() ? durability.getDamage() : 0;
            }
            if (meta.hasCustomName()) {
                name = nameKey(meta.customName());
            }
        }
        return new ItemFingerprint(stack.getType(), potion, cmd, model, damage, name, enchantKey(stack.getEnchantments()));
    }

    public static Integer readCmd(ItemMeta meta) {
        if (meta.hasCustomModelDataComponent()) {
            CustomModelDataComponent component = meta.getCustomModelDataComponent();
            List<Float> floats = component.getFloats();
            if (!floats.isEmpty()) {
                return Math.round(floats.getFirst());
            }
        }
        if (meta.hasCustomModelData()) {
            return meta.getCustomModelData();
        }
        return null;
    }

    public Material material() {
        return material;
    }

    public PotionType potion() {
        return potion;
    }

    public Integer cmd() {
        return cmd;
    }

    public NamespacedKey itemModel() {
        return itemModel;
    }

    // damage taken and null when the item has no durability
    public Integer damage() {
        return damage;
    }

    // custom name as minimessage and null when not renamed
    public String name() {
        return name;
    }

    // enchantments as key and level pairs and empty when none
    public String enchants() {
        return enchants;
    }

    public CooldownMatcher.Probe probe() {
        return new CooldownMatcher.Probe(
                material.name(),
                potion == null ? null : potion.name(),
                cmd,
                itemModel == null ? null : itemModel.asString(),
                damage,
                name,
                enchants);
    }

    public static boolean damageable(Material material) {
        return material.getMaxDurability() > 0;
    }

    public static String nameKey(Component name) {
        return name == null ? null : MiniMessage.miniMessage().serialize(name);
    }

    public static Component nameOf(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return MiniMessage.miniMessage().deserialize(raw);
        } catch (Exception ignored) {
            return Component.text(raw);
        }
    }

    public static String enchantKey(Map<Enchantment, Integer> enchantments) {
        TreeMap<String, Integer> sorted = new TreeMap<>();
        enchantments.forEach((enchantment, level) -> sorted.put(enchantment.getKey().asString(), level));
        StringBuilder out = new StringBuilder();
        sorted.forEach((key, level) -> {
            if (!out.isEmpty()) {
                out.append(',');
            }
            out.append(key).append(':').append(level);
        });
        return out.toString();
    }

    // turns the enchant text back into enchants and skips unknown ones
    public static Map<Enchantment, Integer> enchantsOf(String raw) {
        Map<Enchantment, Integer> out = new java.util.LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return out;
        }
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
        for (String part : raw.split(",")) {
            int split = part.lastIndexOf(':');
            if (split <= 0) {
                continue;
            }
            NamespacedKey key = NamespacedKey.fromString(part.substring(0, split).trim());
            Enchantment enchantment = key == null ? null : registry.get(key);
            if (enchantment == null) {
                continue;
            }
            try {
                out.put(enchantment, Integer.parseInt(part.substring(split + 1).trim()));
            } catch (NumberFormatException ignored) {
                // skip bad level
            }
        }
        return out;
    }

    public static PotionType potionOf(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return PotionType.valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static NamespacedKey modelOf(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return NamespacedKey.fromString(raw);
    }
}
