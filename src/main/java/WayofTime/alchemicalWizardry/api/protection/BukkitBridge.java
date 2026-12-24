package WayofTime.alchemicalWizardry.api.protection;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * The Bukkit side of a hybrid server (Cauldron, Thermos, KCauldron, Crucible), reached by reflection: the mod builds and runs without
 * Bukkit. Every question posts a regular Bukkit event which region plugins (WorldGuard, GriefPrevention...) cancel. A method either
 * answers or throws, {@link ClaimGuard} decides what a question that cannot be asked means.
 */
final class BukkitBridge
{
    private static final ClassLoader LOADER = BukkitBridge.class.getClassLoader();
    private static Boolean present;
    private static boolean ready;

    private static Object pluginManager, attackCause, faceDown, tpCause;
    private static Method callEvent, bukkitEntity, bukkitWorld, getBlockAt, getState, getRelative, itemInHand;
    private static Constructor<?> placeEvent, breakEvent, hitEvent, location, teleportEvent;

    private BukkitBridge()
    {
    }

    /** A hybrid server: the Bukkit API is on the class path. */
    static synchronized boolean present()
    {
        if (present == null)
        {
            try
            {
                Class.forName("org.bukkit.Bukkit", false, LOADER);
                present = Boolean.TRUE;
            } catch (ClassNotFoundException e)
            {
                present = Boolean.FALSE;
            }
        }
        return present;
    }

    private static Class<?> type(String name) throws ClassNotFoundException
    {
        return Class.forName("org.bukkit." + name, false, LOADER);
    }

    private static synchronized void init() throws Exception
    {
        if (ready)
        {
            return;
        }
        Class<?> block = type("block.Block"), face = type("block.BlockFace"), player = type("entity.Player"), entity = type("entity.Entity");
        Class<?> world = type("World"), loc = type("Location");
        pluginManager = type("Bukkit").getMethod("getPluginManager").invoke(null);
        callEvent = type("plugin.PluginManager").getMethod("callEvent", type("event.Event"));
        bukkitEntity = Entity.class.getMethod("getBukkitEntity");
        bukkitWorld = World.class.getMethod("getWorld");
        getBlockAt = world.getMethod("getBlockAt", int.class, int.class, int.class);
        getState = block.getMethod("getState");
        getRelative = block.getMethod("getRelative", face);
        faceDown = face.getField("DOWN").get(null);
        itemInHand = type("entity.HumanEntity").getMethod("getItemInHand");
        placeEvent = type("event.block.BlockPlaceEvent").getConstructor(block, type("block.BlockState"), block, type("inventory.ItemStack"), player, boolean.class);
        breakEvent = type("event.block.BlockBreakEvent").getConstructor(block, player);
        Class<?> cause = type("event.entity.EntityDamageEvent$DamageCause");
        attackCause = cause.getField("ENTITY_ATTACK").get(null);
        hitEvent = type("event.entity.EntityDamageByEntityEvent").getConstructor(entity, entity, cause, double.class);
        location = loc.getConstructor(world, double.class, double.class, double.class, float.class, float.class);
        Class<?> tp = type("event.player.PlayerTeleportEvent$TeleportCause");
        tpCause = tp.getField("ENDER_PEARL").get(null);
        teleportEvent = type("event.player.PlayerTeleportEvent").getConstructor(player, loc, loc, tp);
        if (pluginManager == null)
        {
            throw new IllegalStateException("no plugin manager yet");
        }
        ready = true;
    }

    private static boolean passed(Object event) throws Exception
    {
        callEvent.invoke(pluginManager, event);
        return !(Boolean) event.getClass().getMethod("isCancelled").invoke(event);
    }

    private static Object block(World world, int x, int y, int z) throws Exception
    {
        return getBlockAt.invoke(bukkitWorld.invoke(world), x, y, z);
    }

    static boolean place(EntityPlayer player, World world, int x, int y, int z) throws Exception
    {
        init();
        Object block = block(world, x, y, z), who = bukkitEntity.invoke(player);
        Object event = placeEvent.newInstance(block, getState.invoke(block), getRelative.invoke(block, faceDown), itemInHand.invoke(who), who, true);
        // some plugins refuse with setBuild(false) instead of cancelling
        return passed(event) && (Boolean) event.getClass().getMethod("canBuild").invoke(event);
    }

    static boolean breakBlock(EntityPlayer player, World world, int x, int y, int z) throws Exception
    {
        init();
        return passed(breakEvent.newInstance(block(world, x, y, z), bukkitEntity.invoke(player)));
    }

    /** A trial hit without damage. */
    static boolean hit(Entity attacker, Entity victim) throws Exception
    {
        init();
        return passed(hitEvent.newInstance(bukkitEntity.invoke(attacker), bukkitEntity.invoke(victim), attackCause, 0.0D));
    }

    static boolean teleport(EntityPlayer player, World to, double x, double y, double z) throws Exception
    {
        init();
        Object from = location.newInstance(bukkitWorld.invoke(player.worldObj), player.posX, player.posY, player.posZ, player.rotationYaw, player.rotationPitch);
        Object dest = location.newInstance(bukkitWorld.invoke(to), x, y, z, player.rotationYaw, player.rotationPitch);
        return passed(teleportEvent.newInstance(bukkitEntity.invoke(player), from, dest, tpCause));
    }
}
