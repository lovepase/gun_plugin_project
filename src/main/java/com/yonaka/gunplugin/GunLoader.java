package com.yonaka.gunplugin;

import com.yonaka.gunplugin.grenades.Grenade;
import com.yonaka.gunplugin.guns.*;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;

public class GunLoader {

    Plugin plugin;
    private File dataFolder = null;
    private List<FileConfiguration> newConfigs = new ArrayList<>();
    private HashMap<String, Gun> newGuns = new HashMap<>();
    private HashMap<Integer, String> idMap = new HashMap<>();
    private ClassLoader classLoader = null;

    public GunLoader(Plugin plugin) {
        this.plugin = plugin;
    }

    public void load(String name, FileConfiguration f) {
        ConfigurationSection data = f.getConfigurationSection(name);
        String _name = name.toUpperCase();
        assert data != null;
        Gun gun = new Gun();
        if (data.getString("type").equals("automatic")) {

            AutomaticGun auto = new AutomaticGun();
            setValues(auto, data);
            newGuns.put(_name, auto);
            idMap.put(auto.id, _name);
        } else if (data.getString("type").equals("semiautomatic")) {
            SemiAutomaticGun semi = new SemiAutomaticGun();
            setValues(semi, data);
            newGuns.put(_name, semi);
            idMap.put(semi.id, _name);
        } else if (data.getString("type").equals("pompaction")) {
            PompActionGun pomp = new PompActionGun();
            setValues(pomp, data);
            newGuns.put(_name, pomp);
            idMap.put(pomp.id, _name);
        } else if (data.getString("type").equals("boltaction")) {
            BoltActionGun bolt = new BoltActionGun();
            setValues(bolt, data);
            newGuns.put(_name, bolt);
            idMap.put(bolt.id, _name);
        } else if (data.getString("type").equals("grenade")) {
            Grenade grenade = new Grenade();
            setValues(grenade, data);
            newGuns.put(_name, grenade);
            idMap.put(grenade.id, _name);
        }
    }

    private <T extends Gun> T setValues(T gun, ConfigurationSection data) {
        gun.name = data.getString("name");
        gun.rps = data.getInt("rate");
        gun.id = data.getInt("id");
        gun.slot = data.getInt("slot");
        gun.ammo_speed = data.getDouble("ammo.speed");
        gun.ammo_size = data.getInt("ammo.size");
        gun.bullet_damage = data.getDouble("bullet.damage");
        gun.bullet_damage_head = data.getDouble("bullet.head");
        gun.bullet_speed = data.getDouble("bullet.speed");
        gun.bullet_distance = data.getDouble("bullet.distance");
        gun.scope_amp = data.getInt("scope.amp");
        gun.scope_speed = data.getInt("scope.speed");
        gun.scope_recoil = data.getDouble("scope.accuracy");
        gun.bullet_recoil = data.getDouble("bullet.accuracy");
        gun.recoil = data.getDouble("bullet.recoil");
        gun.bullet_pellet = data.getInt("bullet.pellet",1);
        gun.isArrow = data.getBoolean("bullet.arrow",false);
        gun.grenade_delay = data.getInt("grenade.delay", 0);
        gun.grenade_power = data.getInt("grenade.power", 0);
        return gun;
    }

    protected final ClassLoader getClassLoader() {
        return classLoader;
    }

    public void init(File dataFolder, ClassLoader classLoader) {
        this.dataFolder = dataFolder;
        this.classLoader = classLoader;
    }

    public void reloadConfig(String name) {
        if(!name.endsWith(".yml")) {
            return;
        }
        File configFile = new File(dataFolder, name);
        newConfigs.add(YamlConfiguration.loadConfiguration(configFile));
        /*
        final InputStream defConfigStream = getResource(name);
        if (defConfigStream == null) {
            return;
        }
        for (int i = 0; i < newConfigs.size(); i ++) {
            newConfigs.get(i).setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(defConfigStream, Charsets.UTF_8)));
        }
         */
    }

    public void reloadConfigs() {
        newConfigs.clear();
        if (!this.dataFolder.exists()) {
            this.dataFolder.mkdir();
        }
        for (File f : this.dataFolder.listFiles()) {
            reloadConfig(f.getName());
        }
        toGun();
    }

    public void saveConfig(String name, FileConfiguration file) {
        File configFile = new File(dataFolder, name+".yml");
        try {
            file.save(configFile);
        } catch (IOException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not save config to " + configFile, ex);
        }
    }

    public void saveResource(String resourcePath, boolean replace) {
        if (resourcePath == null || resourcePath.equals("")) {
            throw new IllegalArgumentException("ResourcePath cannot be null or empty");
        }

        resourcePath = resourcePath.replace('\\', '/');
        InputStream in = getResource(resourcePath);
        if (in == null) {
            throw new IllegalArgumentException("The embedded resource '" + resourcePath + "' cannot be found in " + "file");
        }

        File outFile = new File(dataFolder, resourcePath);
        int lastIndex = resourcePath.lastIndexOf('/');
        File outDir = new File(dataFolder, resourcePath.substring(0, lastIndex >= 0 ? lastIndex : 0));

        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        try {
            if (!outFile.exists() || replace) {
                OutputStream out = new FileOutputStream(outFile);
                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }
                out.close();
                in.close();
            } else {
                Bukkit.getLogger().log(Level.WARNING, "Could not save " + outFile.getName() + " to " + outFile + " because " + outFile.getName() + " already exists.");
            }
        } catch (IOException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not save " + outFile.getName() + " to " + outFile, ex);
        }
    }

    public InputStream getResource(String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }

        try {
            URL url = getClassLoader().getResource(filename);

            if (url == null) {
                return null;
            }

            URLConnection connection = url.openConnection();
            connection.setUseCaches(false);
            return connection.getInputStream();
        } catch (IOException ex) {
            return null;
        }
    }

    private void toGun() {
        newGuns.clear();
        for (FileConfiguration f : newConfigs) {
            for (String key : f.getKeys(false)) {
                load(key,f);
            }
        }
    }

    public Gun getGun(String name) {
        return newGuns.get(name);
    }

    public Gun getGunfromId(Integer id) {
        return newGuns.get(idMap.get(id));
    }

    public boolean isGun(String name) {
        return newGuns.containsKey(name);
    }
}
