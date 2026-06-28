package ru.mantiyt.ridefix;

import net.luckperms.api.LuckPerms;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import ru.mantiyt.ridefix.commands.RepairCommand;
import ru.mantiyt.ridefix.database.DatabaseManager;
import ru.mantiyt.ridefix.gui.RepairGUI;
import ru.mantiyt.ridefix.handlers.RepairHandler;
import ru.mantiyt.ridefix.handlers.SlotHandler;
import ru.mantiyt.ridefix.utils.PermissionUtil;

public class RideFix extends JavaPlugin {

    private static RideFix instance;
    private LuckPerms luckPerms;
    private PermissionUtil permissionUtil;
    private RepairGUI repairGUI;
    private SlotHandler slotHandler;
    private RepairHandler repairHandler;
    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        RegisteredServiceProvider<LuckPerms> provider = getServer().getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            luckPerms = provider.getProvider();
        }

        databaseManager = new DatabaseManager(this);
        databaseManager.initialize();

        permissionUtil = new PermissionUtil(this);
        slotHandler = new SlotHandler(this);
        repairHandler = new RepairHandler(this);
        repairGUI = new RepairGUI(this);

        getCommand("repair").setExecutor(new RepairCommand(this));
        getServer().getPluginManager().registerEvents(repairGUI, this);
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        instance = null;
    }

    public static RideFix getInstance() {
        return instance;
    }

    public LuckPerms getLuckPerms() {
        return luckPerms;
    }

    public PermissionUtil getPermissionUtil() {
        return permissionUtil;
    }

    public RepairGUI getRepairGUI() {
        return repairGUI;
    }

    public SlotHandler getSlotHandler() {
        return slotHandler;
    }

    public RepairHandler getRepairHandler() {
        return repairHandler;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}