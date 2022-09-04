package com.yonaka.gunplugin.guns;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class SemiAutomaticGun extends Gun {

    private int lastfire = 0;
    public SemiAutomaticGun() {
        super();
    }

    @Override
    public void shoot() {
        if (reloadTask != null && !reloadTask.isCancelled()) return;
        if (task == null) {
            task = getTask();
        }else if (!task.isCancelled()) {
            task.cancel();
            task = getTask();
        }else {
            lastfire = 0;
            fire();
            task = getTask();
        }
    }

    public boolean getLastFire() {
        lastfire %= rps;
        boolean b = !(lastfire == 0);
        lastfire ++;
        return b;
    }

    public BukkitTask getTask() {
        return new BukkitRunnable() {
            private int count = 0;
            @Override
            public void run() {
                //if (!getLastFire()) fire();
                if (5 <= count) {
                    this.cancel();
                }
                count ++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
}
