package com.yonaka.gunplugin;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.yonaka.gunplugin.guns.Gun;
import com.yonaka.gunplugin.packets.PacketMain;
import com.yonaka.gunplugin.packets.PacketSub;
import com.yonaka.gunplugin.utils.CustomLogFilter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.Logger;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class GunPlugin extends JavaPlugin {
    public static Plugin plugin;
    private static GunLoader gunLoader = null;
    private static GunMain gunMain = null;
    public static ProtocolManager protocolManager;
    public static NamespacedKey KEY;
    public static NamespacedKey DAMAGE_KEY;
    public static NamespacedKey HEAD_DAMAGE_KEY;
    public static NamespacedKey DAMAGE_DISTANCE_KEY;

    @Override
    public void onEnable() {
        // Plugin startup logic
        Bukkit.getLogger().info("Enabled");
        plugin = this;
        KEY = new NamespacedKey(this,"gun_id");
        DAMAGE_KEY = new NamespacedKey(this, "damage");
        HEAD_DAMAGE_KEY = new NamespacedKey(this, "head_damage");
        DAMAGE_DISTANCE_KEY = new NamespacedKey(this, "damage_distance");
        protocolManager = ProtocolLibrary.getProtocolManager();
        protocolManager.addPacketListener(new PacketMain(this,protocolManager));
        protocolManager.addPacketListener(new PacketSub(this,protocolManager));
        getCommand("greload").setExecutor(new GunCommand(this));
        getCommand("gget").setExecutor(new GunCommand(this));
        initResource();
        gunMain = new GunMain(this, gunLoader);
        getServer().getPluginManager().registerEvents(gunMain,this);
        getServer().getPluginManager().registerEvents(new GunListener(this),this);
        registerLoggerFilters(new CustomLogFilter());
    }

    private void initResource() {
        gunLoader = new GunLoader(this);
        File dataFolder = new File("Guns");
        final ClassLoader classLoader = this.getClass().getClassLoader();
        gunLoader.init(dataFolder, classLoader);
        gunLoader.reloadConfigs();
    }

    public void reloadGuns() {
        gunLoader.reloadConfigs();
        gunMain.clearRegisters();
        for (Player p : Bukkit.getOnlinePlayers()) {
            gunMain.registers(p);
        }
    }

    public boolean getGun(Player player, String name) {
        Gun gun = gunMain.getGunData(name);
        if (gun == null) return false;
        player.getInventory().setItem(gun.slot, gun.generate());
        gunMain.registers(player);
        return true;
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private void registerLoggerFilters(Filter... filters) {
        org.apache.logging.log4j.Logger rootLogger = LogManager.getRootLogger();
        if (!(rootLogger instanceof Logger)) {
            // in case the root logger is not the expected instance of Logger, just return
            // because there is something wrong
            return;
        }

        Logger logger = (Logger) rootLogger;
        for (Filter filter : filters) {
            // register all filters onto the root logger
            logger.addFilter(filter);
        }
    }

    public static Gun getGunFromItem(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            return gunLoader.getGunfromId(meta.getPersistentDataContainer().get(KEY, PersistentDataType.INTEGER));
        }
        return null;
    }
}
