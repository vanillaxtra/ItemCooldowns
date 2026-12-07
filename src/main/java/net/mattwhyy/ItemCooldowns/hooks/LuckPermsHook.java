package net.mattwhyy.itemcooldowns.hooks;

import java.util.logging.Logger;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import org.bukkit.entity.Player;

// only class that uses the luckperms api so load it only when luckperms is on
public final class LuckPermsHook implements MetaSource {
    private final LuckPerms api;

    private LuckPermsHook(LuckPerms api) {
        this.api = api;
    }

    public static MetaSource create(Logger logger) {
        try {
            return new LuckPermsHook(LuckPermsProvider.get());
        } catch (IllegalStateException | NoClassDefFoundError exception) {
            logger.warning("LuckPerms is installed but its API is not available: " + exception.getMessage());
            return null;
        }
    }

    @Override
    public String meta(Player player, String key) {
        try {
            return api.getPlayerAdapter(Player.class).getMetaData(player).getMetaValue(key);
        } catch (IllegalStateException exception) {
            return null;
        }
    }
}
