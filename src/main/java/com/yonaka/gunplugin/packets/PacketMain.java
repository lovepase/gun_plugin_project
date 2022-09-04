package com.yonaka.gunplugin.packets;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLogger;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.FuzzyReflection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class PacketMain extends PacketAdapter {
    private static ProtocolManager protocolManager;
    private static Class<?> ArgumentAnchorEye = null;
    private static Object EYE = null;

    public PacketMain(Plugin plugin, ProtocolManager protocolManager) {
        super(plugin, ListenerPriority.HIGH, PacketType.Play.Server.ENTITY_METADATA);
        this.protocolManager = protocolManager;
        this.plugin = plugin;
    }

    @Override
    public void onPacketSending(PacketEvent packetEvent) {
        PacketContainer packet = packetEvent.getPacket();
        Player player = packetEvent.getPlayer();
        int id = packet.getIntegers().read(0);
        EntityType type;
        try { type = packet.getEntityModifier(packetEvent.getPlayer().getWorld()).getValues().get(0).getType(); }
        catch (NullPointerException e) { return; }
        if (type.equals(EntityType.SNOWBALL) || type.equals(EntityType.ARROW)) {
            PacketContainer arrowPacketContainer = new PacketContainer(PacketType.Play.Server.ENTITY_DESTROY);
            arrowPacketContainer.getIntegerArrays().write(0, new int[]{id});
            try {
                protocolManager.sendServerPacket(player, arrowPacketContainer);
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onPacketReceiving(PacketEvent packetEvent) {

    }

    /*
    public static void sendYawChange(Player player, Vector newDirection) {
        if (protocolManager == null)
            protocolManager = ProtocolLibrary.getProtocolManager();
        final PacketContainer yawpack = protocolManager.createPacket(PacketType.Play.Server.LOOK_AT, false);
        if(ArgumentAnchorEye==null) {
            ArgumentAnchorEye = getEnum(PacketType.Play.Server.LOOK_AT.getPacketClass(),0);
            EYE = ArgumentAnchorEye.getEnumConstants()[1];
        }
        yawpack.getModifier().write(4, EYE);
        yawpack.getDoubles().write(0, player.getEyeLocation().getX() + newDirection.getX());
        yawpack.getDoubles().write(1, player.getEyeLocation().getY() + newDirection.getY());
        yawpack.getDoubles().write(2, player.getEyeLocation().getZ() + newDirection.getZ());
        yawpack.getBooleans().write(0, false);
        try {
            protocolManager.sendServerPacket(player, yawpack);
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }*/

    private static Class<?> getEnum(Class<?> clazz, int index) {
        if (clazz == null) {
            return null;
        } else {
            List<Field> enumFields = FuzzyReflection.fromClass(clazz, true).getFieldListByType(Enum.class);
            if (enumFields.size() <= index) {
                ProtocolLogger.debug("Enum field not found at index {0} of {1}", new Object[]{index, clazz});
                return null;
            } else {
                return ((Field)enumFields.get(index)).getType();
            }
        }
    }
}
