package com.yonaka.gunplugin.grenades;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.reflect.FuzzyReflection;
import com.comphenix.protocol.wrappers.AbstractWrapper;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.WrappedRegistry;
import com.yonaka.gunplugin.GunPlugin;
import com.yonaka.gunplugin.VisualRunnable;
import com.yonaka.gunplugin.guns.Gun;
import com.yonaka.gunplugin.utils.GunTrail;
import com.yonaka.gunplugin.utils.GunUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import static com.yonaka.gunplugin.GunPlugin.*;
import static com.yonaka.gunplugin.GunPlugin.KEY;

public class Grenade extends Gun implements Cloneable {
    private Entity entity;
    protected BukkitTask throwTask = null;
    public Grenade() {
        this.plugin = GunPlugin.plugin;
    }

    public ItemStack generate() {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(" ");
        meta.getPersistentDataContainer().set(GunPlugin.KEY, PersistentDataType.INTEGER, id);
        item.setItemMeta(meta);
        return item;
    }

    public void shoot() {
        if (throwTask == null || throwTask.isCancelled()) {
            this.fire();
        }
    }

    public void fillAmmo() {
        m_ammo = ammo_size;
    }

    public void spawnBullet() {
        Vector vel = player.getEyeLocation().getDirection().multiply(bullet_speed);
        World world = player.getWorld();
        Item ball = world.dropItem(player.getEyeLocation(), new ItemStack(Material.SLIME_BALL, 1));
        ball.setPickupDelay(6000);ball.setVelocity(vel);
        entity = ball;
        new BukkitRunnable() {
            @Override
            public void run() {
                explode();
            }
        }.runTaskLater(plugin, 20);
    }

    public void explode() {
        entity.getWorld().createExplosion(entity.getLocation(),grenade_power,false, false);
        entity.remove();
    }

    public Grenade clone(Player player) {
        this.player = player;
        Grenade clone = null;
        try {
            clone = (Grenade) super.clone();
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
        }
        return clone;
    }

    public void setItemName(String name) {
        if (!isGun()) return;
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
    }

    public boolean isGun() {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType()== Material.AIR) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            return false;
        }
        return (id == meta.getPersistentDataContainer().get(KEY, PersistentDataType.INTEGER));
    }

    @Override
    public void reload() {

    }

    @Override
    public boolean fire() {
        if (!isGun()) return false;
        if (m_ammo <= 0) {
            return false;
        }
        throwTask = new BukkitRunnable() {
            private int count = 0;
            @Override
            public void run() {
                this.cancel();
            }
        }.runTaskTimer(plugin, rps, 20);
        //player.sendMessage(String.valueOf(System.currentTimeMillis()));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_EGG_THROW, 1, 1);
        m_ammo --;
        spawnBullet();
        visualRunnable.setActionbar(name + " ◆ " + m_ammo);
        return true;
    }

    public void visualTask() {
        visualRunnable = new VisualRunnable(this);
        visualRunnable.runTaskTimer(plugin, 0, 1);
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public void ads(boolean b) {

    }

    public void allTaskReset() {
        super.allTaskReset();
        cancelTask(throwTask);
    }
}
