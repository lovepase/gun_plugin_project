package com.yonaka.gunplugin.guns;

import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class PompActionGun extends Gun{
        private boolean cocked = true;
        private BukkitTask cockingTask = null;
        @Override
        public void shoot() {
            if (reloadTask != null && !reloadTask.isCancelled()) {
                reloadTask.cancel();
                reloadTicks = 0;
            }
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
            cockingTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (cocked) {
                        visualRunnable.setActionbar(name + " ◆ " + m_ammo);
                        player.playSound(player.getLocation(), Sound.BLOCK_PISTON_CONTRACT, 1, 2);
                        this.cancel();
                    } else {
                        cocked = true;
                        visualRunnable.setActionbar(name + " - " + m_ammo);
                        player.playSound(player.getLocation(), Sound.BLOCK_PISTON_EXTEND, 1, 2);
                    }
                }
            }.runTaskTimer(plugin,Math.max(0,rps-10),rps);
        }

        @Override
        public void reloaded () {
            visualRunnable.setActionbar(name + " ◆ " + m_ammo);
            setItemName(" ");
            if (cockingTask != null && !cockingTask.isCancelled())
                cockingTask.cancel();
            if (reloadTask != null && !reloadTask.isCancelled()) {
                player.playSound(player.getLocation(), Sound.BLOCK_STONE_BUTTON_CLICK_ON, 1, 2);
                reloadTask.cancel();
                reloadTicks = 0;
                if (m_ammo < ammo_size) {
                    reload();
                }
            }
        }

    public void reloading() {
        if (!isGun()) {
            reloaded();
        }
        setItemName("reloading - " + String.format("%.2f", ammo_speed - reloadTicks*0.05d));
        reloadTicks ++;
        if ((ammo_speed/0.05d) < reloadTicks) {
            this.m_ammo ++;
            reloaded();
        }
    }

    public void allTaskReset() {
        super.allTaskReset();
        cancelTask(cockingTask);
    }
}
