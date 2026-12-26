package com.bekvon.bukkit.residence.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;

import com.bekvon.bukkit.residence.containers.Flags;
import com.bekvon.bukkit.residence.listenersCache.PlayerCollideWithEntityCache;
import com.bekvon.bukkit.residence.protection.FlagPermissions;
import com.bekvon.bukkit.residence.Residence;

public class ResidenceListener1_16 implements Listener {

    private final Residence plugin;

    public ResidenceListener1_16(Residence plugin) {
        this.plugin = plugin;
    }

    // Fix players being able to stop vehicles
    // EntityCollideWithEntityEvent prevents players from pushing vehicles but not from stopping them
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onVehicleEntityCollision(VehicleEntityCollisionEvent event) {

        Entity entity = event.getEntity();

        if (FlagPermissions.shouldIgnoreCheck(Flags.push, entity)) {
            return;
        }
        if (!(entity instanceof Player)) {
            return;
        }
        Player player = (Player) entity;
        Vehicle vehicle = event.getVehicle();
        // Guava cache compatibility is only guaranteed on 1.16+; legacy versions may be incompatible.
        PlayerCollideWithEntityCache.PlayerCollideWithEntityKey key = new PlayerCollideWithEntityCache.PlayerCollideWithEntityKey(vehicle, player);

        if (PlayerCollideWithEntityCache.getOrCompute(key, () -> FlagPermissions.shouldDenyAndNotify(player, vehicle, Flags.push, Flags.vehicledestroy))) {
            event.setCancelled(true);
        }
    }
}
