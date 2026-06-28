package ru.mantiyt.ridefix.handlers;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import ru.mantiyt.ridefix.RideFix;

public class RepairHandler {

    public RepairHandler(RideFix plugin) {}

    public void repairItems(Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (item != null && isRepairable(item)) {
                repairItem(item);
            }
        }
    }

    private boolean isRepairable(ItemStack item) {
        Material material = item.getType();
        return material.name().contains("_PICKAXE") ||
                material.name().contains("_AXE") ||
                material.name().contains("_SWORD") ||
                material.name().contains("_SHOVEL") ||
                material.name().contains("_HOE") ||
                material.name().contains("_HELMET") ||
                material.name().contains("_CHESTPLATE") ||
                material.name().contains("_LEGGINGS") ||
                material.name().contains("_BOOTS") ||
                material == Material.BOW ||
                material == Material.FISHING_ROD ||
                material == Material.SHEARS ||
                material == Material.FLINT_AND_STEEL ||
                material == Material.CARROT_ON_A_STICK ||
                material == Material.SHIELD ||
                material == Material.ELYTRA ||
                material == Material.TRIDENT ||
                material == Material.CROSSBOW;
    }

    private void repairItem(ItemStack item) {
        if (item.getItemMeta() instanceof Damageable) {
            Damageable damageable = (Damageable) item.getItemMeta();
            if (damageable.getDamage() > 0) {
                damageable.setDamage(0);
                item.setItemMeta((ItemMeta) damageable);
            }
        }
    }
}