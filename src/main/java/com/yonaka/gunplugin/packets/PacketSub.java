package com.yonaka.gunplugin.packets;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLib;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.*;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class PacketSub extends PacketAdapter {
    private ProtocolManager protocolManager;
    public PacketSub(Plugin plugin, ProtocolManager protocolManager) {
        super(plugin, ListenerPriority.HIGH, PacketType.Play.Client.ENTITY_ACTION);
        this.protocolManager = protocolManager;
        this.plugin = plugin;
    }

    @Override
    public void onPacketSending(PacketEvent packetEvent) {
        PacketContainer packet = packetEvent.getPacket();

    }

    @Override
    public void onPacketReceiving(PacketEvent packetEvent) {

    }
}
