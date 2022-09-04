package com.yonaka.gunplugin.utils;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class GunTrail extends BukkitRunnable {
    Entity bullet;
    Particle particle = Particle.CRIT;
    public GunTrail(Plugin plugin, Entity entity, Player player) {
        bullet = entity;
        Particle.DustOptions dust = new Particle.DustOptions(
                Color.fromRGB(0,0,0), 1);
        player.getWorld().spawnParticle(Particle.REDSTONE, player.getEyeLocation().add(player.getEyeLocation().getDirection()).add(new Vector(0,-0.4,0)), 1, 0.3,0.2,0.3, 0, dust, true);
        this.runTaskTimer(plugin, 1, 1);
    }
    public GunTrail(Plugin plugin, Entity entity, Player player, int type) {
        this(plugin,entity,player);
        particle = Particle.END_ROD;
    }
    @Override
    public void run() {
        if (bullet.isDead()) this.cancel();
        World world = bullet.getWorld();
        Location location = bullet.getLocation();
        location.getWorld().spawnParticle(particle, location, 1, 0.0f, 0.0f, 0.0f, 0, null,false);
    }
}
