package net.mattwhyy.itemcooldowns.features.cooldown;

import java.util.Locale;
import net.mattwhyy.itemcooldowns.hooks.MetaSource;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

// works out each player cooldown from bypass perms and luckperms meta
public final class CooldownPerks {
    public static final String BYPASS_ALL = "itemcooldowns.bypass";
    private static final String BYPASS_PREFIX = "itemcooldowns.bypass.";
    private static final String META_PREFIX = "itemcooldowns.";
    private static final String MULTIPLIER = "itemcooldowns.multiplier";

    private final MetaSource meta;

    public CooldownPerks(MetaSource meta) {
        this.meta = meta;
    }

    public boolean luckPerms() {
        return meta != null;
    }

    public int seconds(Player player, CooldownRule rule, ClickSide side) {
        int base = rule.seconds(side);
        if (base <= 0 || bypass(player, rule)) {
            return 0;
        }
        if (meta == null) {
            return base;
        }
        String key = key(rule);
        int seconds = base;
        Integer override = whole(meta.meta(player, META_PREFIX + key + "." + side.name().toLowerCase(Locale.ROOT)));
        if (override == null) {
            override = whole(meta.meta(player, META_PREFIX + key));
        }
        if (override != null) {
            seconds = override;
        }
        Double factor = decimal(meta.meta(player, MULTIPLIER));
        if (factor != null) {
            seconds = (int) Math.round(seconds * factor);
        }
        return Math.max(0, seconds);
    }

    // item or group name used in perms and meta like ender_pearl or spear
    public static String key(CooldownRule rule) {
        if (rule.grouped()) {
            return rule.group().name().toLowerCase(Locale.ROOT);
        }
        return rule.material().name().toLowerCase(Locale.ROOT);
    }

    private static boolean bypass(Player player, CooldownRule rule) {
        String node = BYPASS_PREFIX + key(rule);
        register(node);
        return player.hasPermission(BYPASS_ALL) || player.hasPermission(node);
    }

    // register the node as false so ops do not bypass by default
    private static void register(String node) {
        var manager = Bukkit.getPluginManager();
        if (manager.getPermission(node) == null) {
            manager.addPermission(new Permission(node, "Skip the " + node.substring(BYPASS_PREFIX.length())
                    + " cooldown", PermissionDefault.FALSE));
        }
    }

    private static Integer whole(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Double decimal(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            double value = Double.parseDouble(raw.trim());
            return Double.isFinite(value) && value >= 0 ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
