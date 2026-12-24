package WayofTime.alchemicalWizardry.api.protection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.UsernameCache;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.world.BlockEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;

/**
 * The one place that answers "may this player change this block" and "may this player harm this entity" for everything in the mod that acts
 * on the world without the player's own click: rituals, sigils, spells, projectiles, the demon village.
 * <p>
 * On a hybrid server the region plugins answer through regular Bukkit events, on plain Forge claim mods answer through BlockEvent. A check
 * that cannot be made refuses. Ask right before the change and only for a block that is going to change: block loggers see these events.
 */
public final class ClaimGuard
{
    private static final Logger LOGGER = LogManager.getLogger("BloodMagic");
    private static final int CACHE_TICKS = 40;
    private static final int CACHE_SIZE = 16384;
    private static final Map<String, long[]> CACHE = new HashMap<String, long[]>();
    private static boolean warned;

    private ClaimGuard()
    {
    }

    /** The player who answers for a ritual or a machine: the online owner, otherwise a stand-in with the owner's name and id. */
    public static EntityPlayer owner(World world, String name)
    {
        if (!(world instanceof WorldServer) || name == null || name.isEmpty())
        {
            return null;
        }
        MinecraftServer server = MinecraftServer.getServer();
        EntityPlayerMP online = server == null ? null : server.getConfigurationManager().func_152612_a(name);
        if (online != null)
        {
            return online;
        }
        UUID id = null;
        for (Map.Entry<UUID, String> entry : UsernameCache.getMap().entrySet())
        {
            if (name.equals(entry.getValue()))
            {
                id = entry.getKey();
            }
        }
        if (id == null)
        {
            id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(Charsets.UTF_8));
        }
        return FakePlayerFactory.get((WorldServer) world, new GameProfile(id, name));
    }

    /** The player behind an entity: himself, the shooter, the owner of a pet or a summon; null - nobody. */
    public static EntityPlayer playerOf(Entity entity)
    {
        for (int i = 0; i < 3 && entity != null; i++)
        {
            if (entity instanceof EntityPlayer)
            {
                return (EntityPlayer) entity;
            }
            Entity next = null;
            if (entity instanceof IEntityOwnable)
            {
                next = ((IEntityOwnable) entity).getOwner();
            }
            else if (entity instanceof EntityThrowable)
            {
                next = ((EntityThrowable) entity).getThrower();
            }
            else if (entity instanceof EntityArrow)
            {
                next = ((EntityArrow) entity).shootingEntity;
            }
            entity = next;
        }
        return null;
    }

    private static boolean editable(EntityPlayer player, World world, int x, int y, int z)
    {
        return player != null && y >= 0 && y < world.getHeight() && world.blockExists(x, y, z) && (player.capabilities.allowEdit || player.capabilities.isCreativeMode)
                && world.canMineBlock(player, x, y, z);
    }

    private static boolean refused(Throwable t)
    {
        if (!warned)
        {
            LOGGER.warn("Region checks do not work on this server, everything they guard is refused", t);
        }
        warned = true;
        return false;
    }

    /** May the player put a block here (the place event is posted, the block is not placed). */
    public static boolean canPlace(EntityPlayer player, World world, int x, int y, int z)
    {
        if (world.isRemote)
        {
            return true;
        }
        if (!editable(player, world, x, y, z))
        {
            return false;
        }
        if (!BukkitBridge.present())
        {
            return !MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(BlockSnapshot.getBlockSnapshot(world, x, y, z), world.getBlock(x, y - 1, z), player));
        }
        try
        {
            return BukkitBridge.place(player, world, x, y, z);
        } catch (Throwable t)
        {
            return refused(t);
        }
    }

    /** May the player remove the block here (the break event is posted, the block stays). Air is asked as placing. */
    public static boolean canBreak(EntityPlayer player, World world, int x, int y, int z)
    {
        if (world.isRemote)
        {
            return true;
        }
        if (!editable(player, world, x, y, z))
        {
            return false;
        }
        Block block = world.getBlock(x, y, z);
        if (block == Blocks.air)
        {
            return canPlace(player, world, x, y, z);
        }
        if (!BukkitBridge.present())
        {
            return !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, block, world.getBlockMetadata(x, y, z), player));
        }
        try
        {
            return BukkitBridge.breakBlock(player, world, x, y, z);
        } catch (Throwable t)
        {
            return refused(t);
        }
    }

    /**
     * The answer of {@link #canBreak} kept for two seconds: for effects that come back to the same place every tick (pulling items, reading
     * a chest, growing plants).
     */
    public static boolean canTouch(EntityPlayer player, World world, int x, int y, int z)
    {
        if (world.isRemote)
        {
            return true;
        }
        if (player == null)
        {
            return false;
        }
        String key = "b" + player.getCommandSenderName() + world.provider.dimensionId + "," + x + "," + y + "," + z;
        Boolean known = cached(key);
        return known != null ? known : remember(key, canBreak(player, world, x, y, z));
    }

    /**
     * May the player (null - nobody answers for the effect) harm, push, move or put an effect on this entity. Hostile mobs always may be
     * hit; players and peaceful creatures are asked with a trial hit, so the pvp flag and the region's members decide.
     */
    public static boolean canHarm(EntityPlayer player, Entity victim)
    {
        if (victim == null || victim.worldObj.isRemote || victim == player || victim instanceof IMob || !(victim instanceof EntityLivingBase))
        {
            return true;
        }
        if (victim instanceof EntityPlayer)
        {
            if (player != null && player.getCommandSenderName().equals(victim.getCommandSenderName()))
            {
                return true;
            }
            if (!isPvp(player, (EntityPlayer) victim))
            {
                return false;
            }
        }
        if (!BukkitBridge.present())
        {
            return true;
        }
        if (player == null)
        {
            return false;
        }
        String key = "h" + player.getCommandSenderName() + "," + victim.getEntityId();
        Boolean known = cached(key);
        if (known != null)
        {
            return known;
        }
        try
        {
            return remember(key, BukkitBridge.hit(player, victim));
        } catch (Throwable t)
        {
            return refused(t);
        }
    }

    private static boolean isPvp(EntityPlayer player, EntityPlayer victim)
    {
        MinecraftServer server = MinecraftServer.getServer();
        return player != null && (server == null || server.isPVPEnabled()) && player.canAttackPlayer(victim);
    }

    /** {@link #canHarm} for the owner of a ritual or a machine. */
    public static boolean canHarm(World world, String ownerName, Entity victim)
    {
        if (victim instanceof IMob)
        {
            return true;
        }
        if (victim instanceof EntityPlayer && victim.getCommandSenderName().equals(ownerName))
        {
            return true;
        }
        return canHarm(owner(world, ownerName), victim);
    }

    /** May the player be moved there (the teleport event is posted). */
    public static boolean canTeleport(EntityPlayer player, World to, double x, double y, double z)
    {
        if (to.isRemote || !BukkitBridge.present())
        {
            return true;
        }
        try
        {
            return BukkitBridge.teleport(player, to, x, y, z);
        } catch (Throwable t)
        {
            return refused(t);
        }
    }

    private static Boolean cached(String key)
    {
        long[] entry = CACHE.get(key);
        long age = entry == null ? -1 : MinecraftServer.getServer().getTickCounter() - entry[0];
        return age >= 0 && age < CACHE_TICKS ? Boolean.valueOf(entry[1] != 0) : null;
    }

    private static boolean remember(String key, boolean answer)
    {
        if (CACHE.size() >= CACHE_SIZE)
        {
            CACHE.clear();
        }
        CACHE.put(key, new long[] {MinecraftServer.getServer().getTickCounter(), answer ? 1 : 0});
        return answer;
    }
}
