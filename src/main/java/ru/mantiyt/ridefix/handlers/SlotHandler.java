package ru.mantiyt.ridefix.handlers;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.entity.Player;
import ru.mantiyt.ridefix.RideFix;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class SlotHandler {

    private final RideFix plugin;
    private final Map<UUID, Integer> purchasedSlotsCache = new HashMap<>();
    private final int PRICE = 1890;
    private PlayerPointsAPI pointsAPI;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public SlotHandler(RideFix plugin) {
        this.plugin = plugin;

        if (plugin.getServer().getPluginManager().getPlugin("PlayerPoints") != null) {
            PlayerPoints playerPoints = (PlayerPoints) plugin.getServer().getPluginManager().getPlugin("PlayerPoints");
            pointsAPI = playerPoints.getAPI();
        }
    }

    public CompletableFuture<Void> loadSlots(UUID uuid) {
        return plugin.getDatabaseManager().getPurchasedSlots(uuid).thenAccept(slots -> {
            purchasedSlotsCache.put(uuid, slots);
        }).exceptionally(throwable -> {
            purchasedSlotsCache.put(uuid, 0);
            return null;
        });
    }

    public CompletableFuture<Boolean> purchaseSlot(Player player, int slot) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();

        int slotIndex = slot - 37;
        UUID uuid = player.getUniqueId();

        if (pointsAPI == null) {
            future.complete(false);
            return future;
        }

        if (!purchasedSlotsCache.containsKey(uuid)) {
            loadSlots(uuid).thenRun(() -> {
                purchaseSlot(player, slot).thenAccept(future::complete);
            });
            return future;
        }

        int owned = purchasedSlotsCache.getOrDefault(uuid, 0);

        if (slotIndex != owned) {
            future.complete(false);
            return future;
        }

        if (owned >= 7) {
            future.complete(false);
            return future;
        }

        int points = pointsAPI.look(uuid);
        if (points < PRICE) {
            future.complete(false);
            return future;
        }

        try {
            boolean success = pointsAPI.take(uuid, PRICE);
            if (success) {
                int newOwned = owned + 1;
                purchasedSlotsCache.put(uuid, newOwned);

                plugin.getDatabaseManager().setPurchasedSlots(uuid, newOwned).thenRun(() -> {
                    future.complete(true);
                }).exceptionally(throwable -> {
                    future.complete(false);
                    return null;
                });
            } else {
                future.complete(false);
            }
        } catch (Exception e) {
            future.complete(false);
        }

        return future;
    }

    public boolean isSlotPurchased(UUID uuid, int slot) {
        if (!purchasedSlotsCache.containsKey(uuid)) {
            loadSlots(uuid);
            return false;
        }
        int slotIndex = slot - 37;
        int owned = purchasedSlotsCache.getOrDefault(uuid, 0);
        return owned > slotIndex;
    }

    public int getPurchasedSlots(UUID uuid) {
        return purchasedSlotsCache.getOrDefault(uuid, 0);
    }

    public int getSlotPrice() {
        return PRICE;
    }

    public PlayerPointsAPI getPointsAPI() {
        return pointsAPI;
    }
}