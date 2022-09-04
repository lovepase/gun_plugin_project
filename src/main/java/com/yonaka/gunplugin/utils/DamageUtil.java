package com.yonaka.gunplugin.utils;

import com.yonaka.gunplugin.GunPlugin;
import com.yonaka.gunplugin.guns.Gun;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.projectiles.ProjectileSource;

public class DamageUtil {
    public static void damage(LivingEntity entity, double d, ProjectileSource source) {
        if (entity.getHealth() - d <= 0) {
            entity.damage(d);
            if (source instanceof Player && entity instanceof Player) {
                Player shooter = (Player) source;
                Gun gun = GunPlugin.getGunFromItem(shooter.getInventory().getItemInMainHand());
                if (gun != null) {
                    String gunName = gun.name;
                    Bukkit.getServer().broadcastMessage(((Player) entity).getDisplayName() + "は" + shooter.getDisplayName() + "の" + gunName + "によって殺害された");
                }
            }
        } else {
            entity.damage(d);
        }
    }
}
