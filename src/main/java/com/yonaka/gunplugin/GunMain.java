package com.yonaka.gunplugin;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.Pair;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.yonaka.gunplugin.guns.Gun;
import com.yonaka.gunplugin.utils.DamageUtil;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static com.yonaka.gunplugin.GunPlugin.*;
import static com.yonaka.gunplugin.utils.GunUtil.getDamagePer;

public class GunMain implements Listener {
    private GunLoader loader;
    private GunPlugin plugin;
    private HashMap<UUID,Gun[]> gunMap = new HashMap<>();
    public static ProtocolManager protocolManager = null;

    public GunMain(GunPlugin plugin, GunLoader loader) {
        this.plugin = plugin;
        this.loader = loader;
        protocolManager = ProtocolLibrary.getProtocolManager();
    }

    public void clearRegisters() {
        for (UUID uuid : gunMap.keySet()) {
            for (Gun gun : gunMap.get(uuid)) {
                if (gun != null)
                    gun.allTaskReset();
            }
        }
        gunMap.clear();
    }

    public Gun[] registers(Player player, Gun[] guns) {
        player.sendMessage("registered");
        Gun[] _guns = new Gun[9];
        for (int i = 0; i < 9; i ++) {
            if (guns[i] == null) continue;
            _guns[i] = guns[i].clone(player);
            _guns[i].fillAmmo();
            _guns[i].visualTask();
        }
        gunMap.put(player.getUniqueId(),_guns);
        return _guns;
    }

    public Gun[] registers (Player p) {
        Gun[] guns = new Gun[9];
        for (int i = 0; i < 9; i++) {
            int id = isGun(p, i);
            if (id != -1) guns[i] = getGunData(id);
        }
        return registers(p, guns);
    }

    private Gun[] getPlayerGuns(Player player) {
        UUID uuid = player.getUniqueId();
        if (!gunMap.containsKey(uuid)) {
            return registers(player);
        }
        return gunMap.get(uuid);
    }

    private Gun getPlayerGun(Player player, int slot) {
        return getPlayerGuns(player)[slot];
    }

    private Gun getPlayerGun(Player player) {
        int slot = player.getInventory().getHeldItemSlot();
        return getPlayerGun(player,slot);
    }

    public Gun getGunData(String name) {
        if (loader.isGun(name)) {
            return loader.getGun(name);
        } else {
            //return loader.getGunfromId(Integer.valueOf(name));
            return null;
        }
    }

    public Gun getGunData(int id) {
        return loader.getGunfromId(id);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            if (isGun(player) != -1) {
                Gun gun = getPlayerGun(player);
                gun.trigger();
            }
        } else if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            if (isGun(player) != -1) {
                Gun gun = getPlayerGun(player);
                if (gun.doAds()) sub_sending(player);
                else cancel_sending(player);
            }
        }
    }

    @EventHandler
    public void onReload(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (isGun(player) != -1) {
            Gun gun = getPlayerGun(player);
            gun.reload();
            gun.ads(false);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHeldItem(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        if (isGun(player) != -1) {
            Gun gun = getPlayerGun(player);
            gun.changeheld();
            gun.ads(false);
        }
    }

    @EventHandler
    private void onHeldItem2(PlayerItemHeldEvent event) {
        int slot = event.getNewSlot();
        Player player = event.getPlayer();
        if (isGun(player, slot) != -1) {
            Gun gun = getPlayerGun(player, slot);
            gun.reloaded();
            gun.ads(false);
        }
    }

    @EventHandler
    public void onHit(ProjectileHitEvent e) {
        if (!(e.getEntity() instanceof Snowball)) return;
        Snowball entity = (Snowball) e.getEntity();
        if (!(entity.getShooter() instanceof Player)) return;
        Player player = (Player)(entity.getShooter());
        //player.sendTitle(" ",ChatColor.GREEN + "^",1,1,1);
        Material mat;
        Location location = e.getEntity().getLocation();
        Location target_loc;
        if (e.getHitBlock() != null) {
            mat = e.getHitBlock().getType();
            target_loc = e.getHitBlock().getLocation();
        } else {
            mat = Material.REDSTONE_BLOCK;
            target_loc = e.getHitEntity().getLocation();
        }
        double dis = target_loc.subtract(location).toVector().length() - 0.5d;
        if (dis > 1d) {
            Vector v = e.getEntity().getVelocity().normalize();
            v.multiply(dis);
            location.add(v.toLocation(location.getWorld()));
        }
        location.getWorld().spawnParticle(Particle.END_ROD, location, 1, 0, 0, 0, 0, null, false);
        location.getWorld().spawnParticle(Particle.BLOCK_CRACK, location, 5, mat.createBlockData());
        //TODO 処理削減ポイント
        if (e.getHitEntity() != null) {
            Entity hitEntity = e.getHitEntity();
            if (hitEntity instanceof Damageable) {
                double height = location.getY() - hitEntity.getLocation().getY();
                double damage = 0d;
                if (1.25d > height) {
                    damage = entity.getPersistentDataContainer().get(DAMAGE_KEY, PersistentDataType.DOUBLE);
                    player.sendTitle(" ",ChatColor.GREEN + "^",1,1,1);
                } else {
                    damage = entity.getPersistentDataContainer().get(HEAD_DAMAGE_KEY, PersistentDataType.DOUBLE);
                    player.sendTitle(" ",ChatColor.RED + "^",1,1,1);
                }
                double p = entity.getPersistentDataContainer().get(DAMAGE_DISTANCE_KEY, PersistentDataType.DOUBLE);
                double d = player.getLocation().distanceSquared(hitEntity.getLocation());
                //player.sendMessage(String.valueOf(damage));
                //player.sendMessage(String.valueOf(getDamagePer(d, p)));
                DamageUtil.damage((LivingEntity) hitEntity,damage*getDamagePer(d, p), (ProjectileSource) player);
                ((LivingEntity) hitEntity).setNoDamageTicks(0);
            }
            e.setCancelled(true);
        }
    }

    public int isGun(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType()== Material.AIR) {
            return -1;
        }
        ItemMeta meta = item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            return -1;
        } else {
            return meta.getPersistentDataContainer().get(KEY, PersistentDataType.INTEGER);
        }
    }

    public int isGun(Player player, int slot) {
        ItemStack item = player.getInventory().getItem(slot);
        if (item == null || item.getType()== Material.AIR) {
            return -1;
        }
        ItemMeta meta = item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            return -1;
        } else {
            return meta.getPersistentDataContainer().get(KEY, PersistentDataType.INTEGER);
        }
    }

    private void sub_sending(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                sub_sending2(player);
            }
        }.runTaskLater(plugin, 5);
    }

    private void cancel_sending(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                cancel_sending2(player);
            }
        }.runTaskLater(plugin, 5);
    }

    private static void sub_sending2(Player player) {
        PacketContainer packet_equip = protocolManager.createPacket(PacketType.Play.Server.ENTITY_EQUIPMENT);
        packet_equip.getIntegers().write(0,player.getEntityId());
        List<Pair<EnumWrappers.ItemSlot, ItemStack>> pairList = new ArrayList<>();
        pairList.add(new Pair<>(EnumWrappers.ItemSlot.MAINHAND, new ItemStack(Material.BOW)));
        packet_equip.getSlotStackPairLists().write(0, pairList);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p != player) {
                try {
                    protocolManager.sendServerPacket(p, packet_equip);
                } catch (InvocationTargetException e) {
                    e.printStackTrace();
                }
            }
        }

        PacketContainer packet_meta = protocolManager.createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet_meta.getIntegers().write(0,player.getEntityId());
        WrappedDataWatcher watcher = new WrappedDataWatcher();
        watcher.setObject(7, WrappedDataWatcher.Registry.get(Byte.class), (byte)0x1);
        packet_meta.getWatchableCollectionModifier().write(0, watcher.getWatchableObjects());
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p != player) {
                try {
                    protocolManager.sendServerPacket(p, packet_meta);
                } catch (InvocationTargetException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static void cancel_sending2(Player player) {
        PacketContainer packet_equip = protocolManager.createPacket(PacketType.Play.Server.ENTITY_EQUIPMENT);
        packet_equip.getIntegers().write(0,player.getEntityId());
        List<Pair<EnumWrappers.ItemSlot, ItemStack>> pairList = new ArrayList<>();
        ItemStack item = player.getInventory().getItemInMainHand();
        pairList.add(new Pair<>(EnumWrappers.ItemSlot.MAINHAND, item));
        packet_equip.getSlotStackPairLists().write(0, pairList);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p != player) {
                try {
                    protocolManager.sendServerPacket(p, packet_equip);
                } catch (InvocationTargetException e) {
                    e.printStackTrace();
                }
            }
        }

        PacketContainer packet_meta = protocolManager.createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet_meta.getIntegers().write(0,player.getEntityId());
        WrappedDataWatcher watcher = new WrappedDataWatcher();
        watcher.setObject(7, WrappedDataWatcher.Registry.get(Byte.class), (byte)0);
        packet_meta.getWatchableCollectionModifier().write(0, watcher.getWatchableObjects());
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p != player) {
                try {
                    protocolManager.sendServerPacket(p, packet_meta);
                } catch (InvocationTargetException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @EventHandler
    public void onItemMigrate(InventoryClickEvent e) {
        ItemStack item = e.getCurrentItem();
        if (item == null) return;
        if (!item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemMigrate(InventoryPickupItemEvent e) {
        ItemStack item = e.getItem().getItemStack();
        if (!item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent e) {
        ItemStack item = e.getItem().getItemStack();
        if (!item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        e.getPlayer().removePotionEffect(PotionEffectType.SLOW);
        ItemStack item = e.getItemDrop().getItemStack();
        if (!item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            e.setCancelled(true);
        }
    }


}
