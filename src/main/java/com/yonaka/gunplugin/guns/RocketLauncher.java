package com.yonaka.gunplugin.guns;

import com.yonaka.gunplugin.utils.GunTrail;
import com.yonaka.gunplugin.utils.GunUtil;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import static com.yonaka.gunplugin.GunPlugin.*;

public class RocketLauncher extends Gun {
    public RocketLauncher() {
        super();
    }

    @Override
    public void shoot() {
        if (reloadTask != null && !reloadTask.isCancelled()) return;
        if (task == null) {
            fire();
            task = getTask();
        }else if (!task.isCancelled()) {
        }else {
            fire();
            task = getTask();
        }
    }

    public BukkitTask getTask() {
        return new BukkitRunnable() {
            @Override
            public void run() {
                this.cancel();
            }
        }.runTaskTimer(plugin, rps, 20);
    }

    @Override
    public void spawnBullet() {
        double recoil = bullet_recoil;
        if (adsing) recoil = scope_recoil;
        Vector vel = GunUtil.getRecoil(player.getEyeLocation().getDirection(), bullet_speed, recoil);
        World world = player.getWorld();
        Fireball ball;
        ball = (Fireball) world.spawnEntity(player.getEyeLocation(), EntityType.SMALL_FIREBALL);
        ball.setShooter(player);
        ball.getPersistentDataContainer().set(KEY, PersistentDataType.INTEGER, id);
        ball.getPersistentDataContainer().set(DAMAGE_KEY, PersistentDataType.DOUBLE, bullet_damage);
        ball.getPersistentDataContainer().set(HEAD_DAMAGE_KEY, PersistentDataType.DOUBLE, bullet_damage_head);
        ball.getPersistentDataContainer().set(DAMAGE_DISTANCE_KEY, PersistentDataType.DOUBLE, bullet_distance);
        ball.setVelocity(vel);
        new GunTrail(plugin, ball, player, 1);
    }
}
