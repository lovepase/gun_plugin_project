package com.yonaka.gunplugin;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Pillager;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;

public class GunListener implements Listener {
    Plugin plugin;
    public int respawn_time = 20*10;
    public GunListener (Plugin plugin) {
        this.plugin = plugin;
    }

    public void onShotArrowFromSkeleton(EntityShootBowEvent e) {
        if (e.getEntity() instanceof Pillager) {
            Pillager pillager = (Pillager) e.getEntity();
            ItemStack bow = pillager.getInventory().getItem(0);
            ItemMeta meta = bow.getItemMeta();
            meta.addEnchant(Enchantment.QUICK_CHARGE,100,true);
            bow.setItemMeta(meta);
            Bukkit.getLogger().info(bow.toString());
            pillager.setArrowCooldown(0);
            ((ProjectileSource)pillager).launchProjectile(Snowball.class);
            e.setCancelled(true);
        }
    }

    public void onDamage(Player victim, Projectile proj, double damage) {
            Player shooter = ((Player) (proj.getShooter()));
            if (victim.getHealth() - damage <= 0d) {
                victim.setHealth(victim.getHealthScale());
                Bukkit.getServer().broadcastMessage(victim.getDisplayName() + " was slain by " + shooter.getDisplayName());
                victim.setGameMode(GameMode.SPECTATOR);
                victim.setSpectatorTarget(shooter);
                new doRespawn(victim).runTaskLater(plugin, respawn_time);
            }
        }
}

class doRespawn extends BukkitRunnable {
    private Player player;
    public doRespawn(Player player) {
        this.player = player;
    }
    @Override
    public void run () {
        //player.teleport(player.getBedSpawnLocation());
        player.setGameMode(GameMode.SURVIVAL);
    }
}
