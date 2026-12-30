\
package dev.zyphervision.rankedsmpxdropfix;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DropFixPlugin extends JavaPlugin implements Listener {
    private final Map<UUID, ItemStack> capturedHammers = new HashMap<>();
    private NamespacedKey hammerKey;

    @Override
    public void onEnable() {
        hammerKey = new NamespacedKey("rankedsmpx", "judgement_hammer");
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("RankedSMPX DropFix enabled. Weapon-kill handling is not modified.");
    }

    // Capture the original Hierarchy Hammer before RankedSMPX removes it in its NORMAL-priority handler.
    @EventHandler(priority = EventPriority.LOWEST)
    public void captureHammer(PlayerDeathEvent event) {
        Player player = event.getEntity();
        ItemStack found = null;
        for (ItemStack item : player.getInventory().getContents()) {
            if (isHierarchyHammer(item)) {
                found = item.clone();
                break;
            }
        }
        if (found == null && isHierarchyHammer(player.getItemOnCursor())) {
            found = player.getItemOnCursor().clone();
        }
        if (found != null) capturedHammers.put(player.getUniqueId(), found);
    }

    // Run after RankedSMPX's normal death listener: restore the hammer to the death drops,
    // then respawn the complete event drop list at the exact death location with zero velocity.
    @EventHandler(priority = EventPriority.HIGHEST)
    public void placeDropsAtDeathLocation(PlayerDeathEvent event) {
        Player player = event.getEntity();
        ItemStack hammer = capturedHammers.remove(player.getUniqueId());
        if (hammer != null) {
            boolean alreadyPresent = event.getDrops().stream().anyMatch(this::isHierarchyHammer);
            if (!alreadyPresent) event.getDrops().add(hammer);
        }

        if (event.getDrops().isEmpty()) return;
        Location deathLocation = player.getLocation().clone();
        ItemStack[] drops = event.getDrops().stream()
                .filter(item -> item != null && !item.getType().isAir())
                .map(ItemStack::clone)
                .toArray(ItemStack[]::new);
        event.getDrops().clear();

        // Delay one tick so the server's normal death-drop routine sees an empty list.
        Bukkit.getScheduler().runTask(this, () -> {
            if (deathLocation.getWorld() == null) return;
            for (ItemStack stack : drops) {
                Item entity = deathLocation.getWorld().dropItem(deathLocation, stack);
                entity.setVelocity(new Vector(0, 0, 0));
                entity.setPickupDelay(10);
            }
        });
    }

    private boolean isHierarchyHammer(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        Byte marker = item.getItemMeta().getPersistentDataContainer()
                .get(hammerKey, PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }
}
