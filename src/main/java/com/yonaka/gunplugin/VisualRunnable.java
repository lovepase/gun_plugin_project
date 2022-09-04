package com.yonaka.gunplugin;

import com.yonaka.gunplugin.guns.Gun;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class VisualRunnable extends BukkitRunnable {
    private Gun gun;
    private String actionbar = "";

    public VisualRunnable(Gun gun) {
        this.gun = gun;
    }

    public void setActionbar (String s) {
        actionbar = s;
    }

    @Override
    public void run() {
        Player player = gun.getPlayer();
        if (!gun.isGun()) return;
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(actionbar));
    }
}
