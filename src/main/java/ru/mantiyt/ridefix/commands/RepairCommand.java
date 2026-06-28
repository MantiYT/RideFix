package ru.mantiyt.ridefix.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.mantiyt.ridefix.RideFix;

public class RepairCommand implements CommandExecutor {

    private final RideFix plugin;

    public RepairCommand(RideFix plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            plugin.getRepairGUI().openMenu(player);
        }
        return true;
    }
}