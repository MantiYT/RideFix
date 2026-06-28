package ru.mantiyt.ridefix.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import ru.mantiyt.ridefix.RideFix;
import ru.mantiyt.ridefix.utils.ColorUtils;

import java.util.*;

public class RepairGUI implements Listener {

    private final RideFix plugin;
    private final Map<UUID, Inventory> openMenus = new HashMap<>();
    private final Map<UUID, Integer> animationTasks = new HashMap<>();

    private final int[] EXTRA_SLOTS = {37, 38, 39, 40, 41, 42, 43};
    private final int[] RANK_SLOTS = {9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35};

    private ItemStack redGlass;
    private ItemStack orangeGlass;
    private ItemStack infoItem;
    private ItemStack repairButton;
    private ItemStack extraSlotItem;

    private final Map<Integer, ItemStack> lockedItems = new HashMap<>();

    public RepairGUI(RideFix plugin) {
        this.plugin = plugin;
        initItems();
        initLockedItems();
    }

    private void initItems() {
        redGlass = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta redMeta = redGlass.getItemMeta();
        redMeta.setDisplayName(ColorUtils.colorize("&#FF0000F&#FF0500u&#FF0900n&#FF3D00T&#FF4000i&#FF4200m&#FF4500e&#FF3300.&#FF1A00s&#FF0000u"));
        redMeta.setLore(Collections.singletonList(" "));
        redGlass.setItemMeta(redMeta);

        orangeGlass = new ItemStack(Material.ORANGE_STAINED_GLASS_PANE);
        ItemMeta orangeMeta = orangeGlass.getItemMeta();
        orangeMeta.setDisplayName(ColorUtils.colorize("&#FF5B00F&#FF5700u&#FF5200n&#FF1E00T&#FF1700i&#FF1100m&#FF0A00e&#FF3300.&#FF4700s&#FF5B00u"));
        orangeMeta.setLore(Collections.singletonList(" "));
        orangeGlass.setItemMeta(orangeMeta);

        infoItem = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.setDisplayName(ColorUtils.colorize("&#FF0000[●] &#FF6600Чтобы починить:"));
        infoMeta.setLore(ColorUtils.colorize(Arrays.asList(
                "  &#FF66001. &#FFFFE6Заполните пустые &#FFFF00слоты",
                "  &#FF66002. &#FFFFE6Нажмите на &#00FF00зелёную&#FFFFE6 кнопку",
                "",
                "&#FFFFE6Покупайте &#FFFF00дополнительные",
                "&#FFFFE6слоты, чтобы чинить",
                "&#FFFFE6больше вещей за раз"
        )));
        infoItem.setItemMeta(infoMeta);

        repairButton = new ItemStack(Material.GRAY_DYE);
        ItemMeta repairMeta = repairButton.getItemMeta();
        repairMeta.setDisplayName(ColorUtils.colorize("&#FF6600[⚒]&#FFFFE6 Починить предметы"));
        repairMeta.setLore(ColorUtils.colorize(Arrays.asList(
                "",
                "&#FFFFE6Положите сломанные",
                "&#FFFFE6предметы в слоты"
        )));
        repairButton.setItemMeta(repairMeta);

        extraSlotItem = new ItemStack(Material.ITEM_FRAME);
        ItemMeta extraMeta = extraSlotItem.getItemMeta();
        extraMeta.setDisplayName(ColorUtils.colorize("&#FF0000[＄]&#FF6600 Дополнительный слот"));
        extraMeta.setLore(ColorUtils.colorize(Arrays.asList(
                "&#FF0000&m                         ",
                "&#00FF00＄ &#FFFFE6Стоимость: &#00FF001,890 ТК",
                "&#009933⛁ &#FFFFE6Баланс: &#0099330 ТК",
                "&#FF0000&m                         ",
                "&#FF6600➥ Нажмите для покупки"
        )));
        extraSlotItem.setItemMeta(extraMeta);
    }

    private void initLockedItems() {
        lockedItems.put(9, createLockedItem(Material.ORANGE_DYE, "Главы"));
        lockedItems.put(10, createLockedItem(Material.PURPLE_DYE, "Элиты"));
        lockedItems.put(11, createLockedItem(Material.PURPLE_DYE, "Элиты"));
        lockedItems.put(12, createLockedItem(Material.CYAN_DYE, "Титана"));
        lockedItems.put(13, createLockedItem(Material.CYAN_DYE, "Титана"));
        for (int i = 14; i <= 17; i++) {
            lockedItems.put(i, createLockedItem(Material.YELLOW_DYE, "Принца"));
        }
        for (int i = 18; i <= 26; i++) {
            lockedItems.put(i, createLockedItem(Material.RED_DYE, "Князя"));
        }
        for (int i = 27; i <= 35; i++) {
            lockedItems.put(i, createLockedItem(Material.BLACK_DYE, "Герцога"));
        }
    }

    private ItemStack createLockedItem(Material material, String rankName) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ColorUtils.colorize("&#FF0000[✘] &#FF6666Слот заблокирован!"));
        meta.setLore(ColorUtils.colorize(Arrays.asList(
                "",
                "&#FFFF00⚠ &#FFFFE6Доступен для:",
                "  &#FF6600● &#FFFFE6Привилегия от &#FFFF00" + rankName
        )));
        item.setItemMeta(meta);
        return item;
    }

    public void openMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, ColorUtils.colorize("&#FF0000&l⚒ &#FF6600&lЭкстра починка"));

        for (int i = 0; i < 54; i++) {
            if (i == 4) {
                inv.setItem(i, infoItem);
            } else if (i == 49) {
                inv.setItem(i, repairButton);
            } else if (i >= 9 && i <= 35) {
                if (!plugin.getPermissionUtil().hasAccessToSlot(player, i)) {
                    inv.setItem(i, lockedItems.get(i));
                }
            } else if (i >= 37 && i <= 43) {
                if (!plugin.getSlotHandler().isSlotPurchased(player.getUniqueId(), i)) {
                    inv.setItem(i, extraSlotItem);
                }
            } else {
                inv.setItem(i, redGlass);
            }
        }

        player.openInventory(inv);
        openMenus.put(player.getUniqueId(), inv);

        startAnimation(player, inv);
    }

    private void startAnimation(Player player, Inventory inv) {
        plugin.getSlotHandler().loadSlots(player.getUniqueId()).thenRun(() -> {
            BukkitRunnable runnable = new BukkitRunnable() {
                int tick = 0;

                @Override
                public void run() {
                    if (!openMenus.containsKey(player.getUniqueId())) {
                        cancel();
                        animationTasks.remove(player.getUniqueId());
                        return;
                    }

                    updateAnimation(inv, tick, player);
                    tick++;

                    if (tick >= 10) {
                        finishAnimation(inv, player);
                        cancel();
                        animationTasks.remove(player.getUniqueId());
                    }
                }
            };

            runnable.runTaskTimer(plugin, 0L, 2L);
            animationTasks.put(player.getUniqueId(), runnable.getTaskId());
        });
    }

    private void updateAnimation(Inventory inv, int tick, Player player) {
        switch (tick) {
            case 0:
                for (int slot = 0; slot < 54; slot++) {
                    if (slot == 4 || slot == 49) continue;
                    if (slot >= 9 && slot <= 35) {
                        if (plugin.getPermissionUtil().hasAccessToSlot(player, slot)) {
                            inv.setItem(slot, null);
                        }
                    }
                }
                setRedGlassSlots(inv, new int[]{0,1,7,8,36,44,45,46,52,53});
                setOrangeGlassSlots(inv, new int[]{2,3,5,6,47,48,50,51});
                break;
            case 1:
                setOrangeGlassSlots(inv, new int[]{47,48,50,51});
                break;
            case 2:
                setOrangeGlassSlots(inv, new int[]{28,29});
                break;
            case 3:
                setOrangeGlassSlots(inv, new int[]{30,31,32,33,34});
                break;
            case 4:
                setOrangeGlassSlots(inv, new int[]{19,20,21,22,23,24,25});
                break;
            case 5:
                setOrangeGlassSlots(inv, new int[]{10,11,12,13,14,15,16});
                break;
            case 6:
                setOrangeGlassSlots(inv, new int[]{37,38,39,40,41,42,43});
                break;
            case 7:
                for (int slot = 27; slot <= 35; slot++) {
                    if (!plugin.getPermissionUtil().hasAccessToSlot(player, slot)) {
                        inv.setItem(slot, createLockedItem(Material.BLACK_DYE, "Герцога"));
                    }
                }
                break;
            case 8:
                for (int slot = 18; slot <= 26; slot++) {
                    if (!plugin.getPermissionUtil().hasAccessToSlot(player, slot)) {
                        inv.setItem(slot, createLockedItem(Material.RED_DYE, "Князя"));
                    }
                }
                break;
            case 9:
                if (!plugin.getPermissionUtil().hasAccessToSlot(player, 9)) {
                    inv.setItem(9, createLockedItem(Material.ORANGE_DYE, "Главы"));
                }
                if (!plugin.getPermissionUtil().hasAccessToSlot(player, 10)) {
                    inv.setItem(10, createLockedItem(Material.PURPLE_DYE, "Элиты"));
                }
                if (!plugin.getPermissionUtil().hasAccessToSlot(player, 11)) {
                    inv.setItem(11, createLockedItem(Material.PURPLE_DYE, "Элиты"));
                }
                if (!plugin.getPermissionUtil().hasAccessToSlot(player, 12)) {
                    inv.setItem(12, createLockedItem(Material.CYAN_DYE, "Титана"));
                }
                if (!plugin.getPermissionUtil().hasAccessToSlot(player, 13)) {
                    inv.setItem(13, createLockedItem(Material.CYAN_DYE, "Титана"));
                }
                for (int i = 14; i <= 17; i++) {
                    if (!plugin.getPermissionUtil().hasAccessToSlot(player, i)) {
                        inv.setItem(i, createLockedItem(Material.YELLOW_DYE, "Принца"));
                    }
                }
                break;
        }
    }

    private void finishAnimation(Inventory inv, Player player) {
        for (int slot = 0; slot < 54; slot++) {
            if (slot == 4) {
                inv.setItem(slot, infoItem);
            } else if (slot == 49) {
                inv.setItem(slot, repairButton);
            } else if (slot >= 9 && slot <= 35) {
                if (!plugin.getPermissionUtil().hasAccessToSlot(player, slot)) {
                    inv.setItem(slot, lockedItems.get(slot));
                } else {
                    inv.setItem(slot, null);
                }
            } else if (slot >= 37 && slot <= 43) {
                if (!plugin.getSlotHandler().isSlotPurchased(player.getUniqueId(), slot)) {
                    inv.setItem(slot, extraSlotItem);
                } else {
                    inv.setItem(slot, null);
                }
            } else {
                inv.setItem(slot, redGlass);
            }
        }
    }

    private void setRedGlassSlots(Inventory inv, int[] slots) {
        for (int slot : slots) {
            inv.setItem(slot, redGlass);
        }
    }

    private void setOrangeGlassSlots(Inventory inv, int[] slots) {
        for (int slot : slots) {
            inv.setItem(slot, orangeGlass);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (!event.getView().getTitle().equals(ColorUtils.colorize("&#FF0000&l⚒ &#FF6600&lЭкстра починка"))) return;

        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        event.setCancelled(true);

        if (slot == 49) {
            plugin.getRepairHandler().repairItems(event.getInventory());
            return;
        }

        if (slot >= 37 && slot <= 43) {
            if (!plugin.getSlotHandler().isSlotPurchased(player.getUniqueId(), slot)) {
                plugin.getSlotHandler().purchaseSlot(player, slot);
                Inventory inv = event.getInventory();
                if (plugin.getSlotHandler().isSlotPurchased(player.getUniqueId(), slot)) {
                    inv.setItem(slot, null);
                } else {
                    inv.setItem(slot, extraSlotItem);
                }
                player.updateInventory();
            } else {
                ItemStack cursor = event.getCursor();
                if (cursor != null && cursor.getType() != Material.AIR) {
                    ItemStack current = event.getCurrentItem();
                    event.setCurrentItem(cursor.clone());
                    event.setCursor(current);
                }
            }
            return;
        }

        if (slot >= 9 && slot <= 35) {
            if (plugin.getPermissionUtil().hasAccessToSlot(player, slot)) {
                ItemStack cursor = event.getCursor();
                if (cursor != null && cursor.getType() != Material.AIR) {
                    ItemStack current = event.getCurrentItem();
                    event.setCurrentItem(cursor.clone());
                    event.setCursor(current);
                }
            }
            return;
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (!event.getView().getTitle().equals(ColorUtils.colorize("&#FF0000&l⚒ &#FF6600&lЭкстра починка"))) return;

        for (Integer slot : event.getRawSlots()) {
            if (slot == 4 || slot == 49) {
                event.setCancelled(true);
                return;
            }
            if (slot >= 0 && slot < 9 || slot >= 36 && slot <= 44 || slot >= 45 && slot <= 53) {
                if (slot < 9 || slot > 35) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        openMenus.remove(uuid);

        if (animationTasks.containsKey(uuid)) {
            Bukkit.getScheduler().cancelTask(animationTasks.get(uuid));
            animationTasks.remove(uuid);
        }
    }
}