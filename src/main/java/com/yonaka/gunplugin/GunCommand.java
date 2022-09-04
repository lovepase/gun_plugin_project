package com.yonaka.gunplugin;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GunCommand implements CommandExecutor {
    GunPlugin plugin;
    public GunCommand(GunPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("greload")) { //親コマンドの判定
            sender.sendMessage("reloaded");
            plugin.reloadGuns();
            for (World w : sender.getServer().getWorlds()) {
                if (w.getGameRuleValue(GameRule.SEND_COMMAND_FEEDBACK)) {
                    w.setGameRule(GameRule.SEND_COMMAND_FEEDBACK, false);
                }
            }
            return true;
        } else if (command.getName().equalsIgnoreCase("gget")) {
            if (0 < args.length) {
                if (args.length == 1 && sender instanceof Player) {
                    return plugin.getGun((Player) sender, args[0].toUpperCase());
                }
                else if (args.length == 2) {
                    return plugin.getGun(Bukkit.getPlayer(args[0]), args[1].toUpperCase());
                }
            }
        }
        return false;
    }
}
