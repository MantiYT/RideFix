package ru.mantiyt.ridefix.utils;

import org.bukkit.entity.Player;
import ru.mantiyt.ridefix.RideFix;

public class PermissionUtil {

    private final RideFix plugin;

    public PermissionUtil(RideFix plugin) {
        this.plugin = plugin;
    }

    public boolean hasAccessToSlot(Player player, int slot) {
        if (slot == 9) return player.hasPermission("ridefix.glava");
        if (slot == 10 || slot == 11) return player.hasPermission("ridefix.elite");
        if (slot == 12 || slot == 13) return player.hasPermission("ridefix.titan");
        if (slot >= 14 && slot <= 17) return player.hasPermission("ridefix.princ");
        if (slot >= 18 && slot <= 26) return player.hasPermission("ridefix.knyaz");
        if (slot >= 27 && slot <= 35) return player.hasPermission("ridefix.hercog");
        return true;
    }
}