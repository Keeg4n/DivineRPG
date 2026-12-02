package net.divinerpg.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

import org.apache.logging.log4j.LogManager;

/**
 * Asks the server whether a player may teleport by an item (the Ender Scepter, the Teleportation Crystal). On a hybrid server
 * (Cauldron, Thermos, KCauldron, Crucible) the regular Bukkit teleport event with cause ENDER_PEARL is fired, so region plugins
 * (WorldGuard and others) can cancel it, as they do for an ender pearl. Bukkit is reached only by reflection: the hybrid core puts the
 * Bukkit API on the class path and adds Entity.getBukkitEntity() and World.getWorld(). On plain Forge there is no Bukkit API, no region
 * plugins, and the teleport is always allowed. If the check fails on a hybrid server, that teleport is refused and the error is logged
 * once; the next teleport is checked again.
 */
public final class TeleportGuard {

    private static final ClassLoader LOADER = TeleportGuard.class.getClassLoader();
    /** null - not looked up yet, FALSE - plain Forge, TRUE - the Bukkit API is there. */
    private static Boolean hybrid;
    private static boolean ready, warned;
    private static Method bukkitEntity, bukkitWorld, playerLocation, pluginManager, callEvent, isCancelled;
    private static Constructor<?> location, event;
    private static Object cause;

    private TeleportGuard() {}

    private static synchronized boolean hybrid() {
        if (hybrid == null) {
            try {
                Class.forName("org.bukkit.Bukkit", false, LOADER);
                hybrid = Boolean.TRUE;
            } catch (ClassNotFoundException e) {
                hybrid = Boolean.FALSE;
            } catch (Throwable t) {
                hybrid = Boolean.TRUE; // there, but broken: the check fails and refuses
            }
        }
        return hybrid;
    }

    /** The Bukkit classes and members, looked up again at each teleport until found. */
    private static synchronized void init() throws Exception {
        if (ready) return;
        Class<?> bukkit = Class.forName("org.bukkit.Bukkit", false, LOADER);
        Class<?> world = Class.forName("org.bukkit.World", false, LOADER);
        Class<?> player = Class.forName("org.bukkit.entity.Player", false, LOADER);
        Class<?> loc = Class.forName("org.bukkit.Location", false, LOADER);
        Class<?> causeCls = Class.forName("org.bukkit.event.player.PlayerTeleportEvent$TeleportCause", false, LOADER);
        Class<?> ev = Class.forName("org.bukkit.event.player.PlayerTeleportEvent", false, LOADER);
        Class<?> evBase = Class.forName("org.bukkit.event.Event", false, LOADER);
        bukkitEntity = Entity.class.getMethod("getBukkitEntity");
        bukkitWorld = World.class.getMethod("getWorld");
        playerLocation = player.getMethod("getLocation");
        pluginManager = bukkit.getMethod("getPluginManager");
        callEvent = pluginManager.getReturnType().getMethod("callEvent", evBase);
        isCancelled = ev.getMethod("isCancelled");
        location = loc.getConstructor(world, double.class, double.class, double.class, float.class, float.class);
        event = ev.getConstructor(player, loc, loc, causeCls);
        cause = null;
        for (Object c : causeCls.getEnumConstants()) if ("ENDER_PEARL".equals(c.toString())) cause = c;
        if (cause == null) throw new NoSuchFieldException("PlayerTeleportEvent.TeleportCause.ENDER_PEARL");
        ready = true;
    }

    private static synchronized void warn(Throwable t) {
        if (warned) return;
        warned = true;
        LogManager.getLogger("DivineRPG").warn("Teleport check in protected regions failed - such a teleport is refused, the next one is checked again: {}", t.toString());
    }

    /** Whether the server allows the player to teleport from where they stand to (x, y, z) in the world to. Always true on the client. */
    public static boolean allowed(EntityPlayer p, World to, double x, double y, double z) {
        if (!(p instanceof EntityPlayerMP) || p instanceof FakePlayer || to == null) return true;
        if (!hybrid()) return true; // plain Forge: no region plugins
        try {
            init();
            Object bp = bukkitEntity.invoke(p);
            Object dest = location.newInstance(bukkitWorld.invoke(to), x, y, z, p.rotationYaw, p.rotationPitch);
            Object e = event.newInstance(bp, playerLocation.invoke(bp), dest, cause);
            callEvent.invoke(pluginManager.invoke(null), e);
            return !(Boolean) isCancelled.invoke(e);
        } catch (Throwable t) {
            warn(t);
            return false;
        }
    }

    /** The same, with a message to the player when refused. */
    public static boolean check(EntityPlayer p, World to, double x, double y, double z) {
        if (allowed(p, to, x, y, z)) return true;
        p.addChatMessage(new ChatComponentTranslation("message.teleport.denied"));
        return false;
    }
}
