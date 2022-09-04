package com.yonaka.gunplugin.guns;

import com.yonaka.gunplugin.GunPlugin;
import com.yonaka.gunplugin.VisualRunnable;
import com.yonaka.gunplugin.utils.GunTrail;
import com.yonaka.gunplugin.utils.GunUtil;
import org.bukkit.Bukkit;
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

import static com.yonaka.gunplugin.GunPlugin.*;

public class Gun implements Cloneable {
    protected Plugin plugin;
    protected Player player;
    protected BukkitTask task = null;
    protected BukkitTask reloadTask = null;
    protected VisualRunnable visualRunnable = null;
    public Gun() {
        this.plugin = GunPlugin.plugin;
    }

    public String name = "Gun";
    public int id = 999;
    public int slot = -1;
    public int ammo_size = 0;
    public int rps = 0;
    public double recoil = 0d;
    public double ammo_speed = 0d;
    public int bullet_pellet = 1;
    public double bullet_speed = 0d;
    public double bullet_damage = 0d;
    public double bullet_recoil = 0d;
    public double scope_recoil = 0d;
    public double bullet_damage_head = 0d;
    public double bullet_distance = 0;
    public int scope_amp = 0;
    public int scope_speed = 0;
    public boolean isArrow = false;
    public int grenade_delay = 0;
    public int grenade_power = 0;
    protected int m_ammo = 0;
    public ItemStack item = new ItemStack(Material.DIAMOND_AXE);

    public ItemStack generate() {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(" ");
        meta.getPersistentDataContainer().set(GunPlugin.KEY, PersistentDataType.INTEGER, id);
        meta.setCustomModelData(id);
        item.setItemMeta(meta);
        return item;
    }

    public void trigger() {
        if (player.getAttackCooldown() < 1d) return;
        shoot();
    }

    public void shoot() {
        if (reloadTask != null && !reloadTask.isCancelled()) return;
        fire();
    }

    protected int reloadTicks = 0;
    public void reload() {
        if (reloadTask != null && !reloadTask.isCancelled()) return;
        if (m_ammo == ammo_size) return;
        ads(false);
        reloadTask = new BukkitRunnable() {
            @Override
            public void run() {
                reloading();
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    public void reloading() {
        if (!isGun()) {
            reloaded();
        }
        setItemName("reloading - " + String.format("%.2f", ammo_speed - reloadTicks*0.05d));
        reloadTicks ++;
        if ((ammo_speed/0.05d) < reloadTicks) {
            this.m_ammo = this.ammo_size;
            reloaded();
        }
    }

    public void fillAmmo() {
        m_ammo = ammo_size;
    }

    public void reloaded () {
        visualRunnable.setActionbar(name + " ◆ " + m_ammo);
        setItemName(" ");
        if (reloadTask == null || reloadTask.isCancelled()) return;
        reloadTask.cancel();
        reloadTicks = 0;
    }

    public void changeheld () {
        setItemName(" ");
        if (reloadTask == null || reloadTask.isCancelled()) return;
        reloadTask.cancel();
        reloadTicks = 0;
    }

    @SuppressWarnings("deprecation")
    private double getAcc() {
        double acc = bullet_recoil;
        if (adsing) acc = scope_recoil;
        acc *= player.isOnGround() ? 1d : 0.5d;
        return acc;
    }

    public void spawnBullet() {
        Vector vel = GunUtil.getRecoil(player.getEyeLocation().getDirection(), bullet_speed, getAcc());
        World world = player.getWorld();
        Projectile ball;
        if (!isArrow) ball = (Snowball) world.spawnEntity(player.getEyeLocation(), EntityType.SNOWBALL);
        else ball = (Arrow) world.spawnEntity(player.getEyeLocation(), EntityType.ARROW);
        ball.setShooter(player);
        ball.getPersistentDataContainer().set(KEY, PersistentDataType.INTEGER, id);
        ball.getPersistentDataContainer().set(DAMAGE_KEY, PersistentDataType.DOUBLE, bullet_damage);
        ball.getPersistentDataContainer().set(HEAD_DAMAGE_KEY, PersistentDataType.DOUBLE, bullet_damage_head);
        ball.getPersistentDataContainer().set(DAMAGE_DISTANCE_KEY, PersistentDataType.DOUBLE, bullet_distance);
        ball.setVelocity(vel);
        new GunTrail(plugin, ball, player);
    }

    public Gun clone(Player player) {
        this.player = player;
        Gun clone = null;
        try {
            clone = (Gun) super.clone();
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

    public boolean fire() {
        if (!isGun()) return false;
        if (m_ammo <= 0) {
            reload();
            return false;
        }
        //player.sendMessage(String.valueOf(System.currentTimeMillis()));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, 1, 1);
        m_ammo --;
        for (int i = 0; i < bullet_pellet; i ++) {
            spawnBullet();
        }
        String command1 = String.join(" ",new String[] {"execute","at",player.getName(),"as",player.getName(),"run"});
        String command2 = String.join(" ",new String[] {command1,"tp @p ~ ~ ~ ~ ~-"+String.format("%.2f",recoil)});
        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), command2);
        visualRunnable.setActionbar(name + " ◆ " + m_ammo);
        return true;
    }

    public void visualTask() {
        visualRunnable = new VisualRunnable(this);
        visualRunnable.runTaskTimer(plugin, 0, 1);
    }

    protected boolean adsing = false;
    public void ads() {
        if (adsing) ads(false);
        else ads(true);
    }

    public void ads(boolean b) {
        PotionEffect potionEffect;
        setAdsItem(b);
        if (b) {
            adsing = true;
            player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 3);
            potionEffect = new PotionEffect(PotionEffectType.SLOW,6000,scope_amp,false, false);
            player.addPotionEffect(potionEffect);
        }
        else {
            adsing = false;
            player.removePotionEffect(PotionEffectType.SLOW);
        }
    }

    private void setAdsItem(boolean b) {
        if (!isGun()) return;
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();
        if (b) {
            meta.setCustomModelData(id + 1);
        } else {
            meta.setCustomModelData(id);
        }
        item.setItemMeta(meta);
    }

    public boolean doAds() {
        ads();
        return adsing;
    }

    public Player getPlayer() {
        return player;
    }

    public void allTaskReset() {
        cancelTask(task);
        cancelTask(reloadTask);
        visualRunnable.cancel();
    }

    public void cancelTask(BukkitTask task) {
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }
}
