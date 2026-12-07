package net.mattwhyy.itemcooldowns.hooks;

import org.bukkit.entity.Player;

// reads a player meta value and gives null when it is not set
@FunctionalInterface
public interface MetaSource {
    String meta(Player player, String key);
}
