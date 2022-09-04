package com.yonaka.gunplugin.guns;

import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class BoltActionGun extends Gun{

    private boolean cocked = true;
    private BukkitTask cockingTask = null;
    @Override
    public void shoot() {
        if (reloadTask != null && !reloadTask.isCancelled()) return;
        if (cockingTask != null && !cockingTask.isCancelled()) return;
        if (cocked) {
            boolean b = fire();
            if (b) Cocking();
        } else {
            Cocking();
        }
    }

    public void Cocking() {
        cocked = false;
        visualRunnable.setActionbar(name + " ◇ " + m_ammo);
        player.playSound(player.getLocation(), Sound.BLOCK_PISTON_EXTEND, 1, 2);
        cockingTask = new BukkitRunnable() {
            @Override
            public void run() {
                player.playSound(player.getLocation(), Sound.BLOCK_PISTON_CONTRACT, 1, 2);
                if (cocked) {
                    visualRunnable.setActionbar(name + " ◆ " + m_ammo);
                    this.cancel();
                } else {
                    cocked = true;
                    visualRunnable.setActionbar(name + " - " + m_ammo);
                }
            }
        }.runTaskTimer(plugin,(int)rps/2,rps);
    }

    @Override
    public void reloaded () {
        super.reloaded();
        if (cockingTask != null && !cockingTask.isCancelled())
            cockingTask.cancel();
    }

    public void allTaskReset() {
        cancelTask(task);
        cancelTask(reloadTask);
        cancelTask(cockingTask);
    }
}
