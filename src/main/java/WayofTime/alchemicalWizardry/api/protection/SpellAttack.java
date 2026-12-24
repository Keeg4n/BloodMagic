package WayofTime.alchemicalWizardry.api.protection;

import java.util.Iterator;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * What the simple spells and their projectiles may do. The projectiles are also thrown by mobs: a mob without a player behind it keeps doing
 * its damage and changes blocks only if the mobGriefing rule lets it, a projectile that has lost its thrower does nothing.
 */
public final class SpellAttack
{
    private SpellAttack()
    {
    }

    public static boolean mayHarm(Entity thrower, Entity victim)
    {
        EntityPlayer player = ClaimGuard.playerOf(thrower);
        return player == null ? thrower != null : SpellGuard.canAffect(player, victim);
    }

    public static boolean mayPlace(Entity thrower, World world, int x, int y, int z)
    {
        if (world.isRemote || thrower == null)
        {
            return false;
        }
        EntityPlayer player = ClaimGuard.playerOf(thrower);
        return player == null ? world.getGameRules().getGameRuleBooleanValue("mobGriefing") : ClaimGuard.canPlace(player, world, x, y, z);
    }

    /** Everything living around may be hurt by the thrower. */
    private static boolean mayHarmAround(Entity thrower, World world, double x, double y, double z, double radius)
    {
        List victims = world.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        for (Object victim : victims)
        {
            if (victim != thrower && !mayHarm(thrower, (Entity) victim))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * An explosion made by a player: attributed to them, takes only the blocks they may break, and does not happen at all next to somebody they
     * may not hurt, because the push cannot be refused separately.
     */
    public static void explode(EntityPlayer player, World world, double x, double y, double z, float size, boolean breaksBlocks)
    {
        if (world.isRemote || !mayHarmAround(player, world, x, y, z, size * 2 + 1))
        {
            return;
        }

        Explosion explosion = new Explosion(world, player, x, y, z, size);
        explosion.isSmoking = breaksBlocks;
        if (ForgeEventFactory.onExplosionStart(world, explosion))
        {
            return;
        }
        explosion.doExplosionA();
        keepAllowedBlocks(player, world, explosion);
        explosion.doExplosionB(false);
        sendToPlayers(world, explosion, size);
    }

    private static void keepAllowedBlocks(EntityPlayer player, World world, Explosion explosion)
    {
        if (!explosion.isSmoking)
        {
            explosion.affectedBlockPositions.clear();
            return;
        }
        for (Iterator iterator = explosion.affectedBlockPositions.iterator(); iterator.hasNext(); )
        {
            ChunkPosition pos = (ChunkPosition) iterator.next();
            if (!world.isAirBlock(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ) && !ClaimGuard.canBreak(player, world, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ))
            {
                iterator.remove();
            }
        }
    }

    private static void sendToPlayers(World world, Explosion explosion, float size)
    {
        double x = explosion.explosionX;
        double y = explosion.explosionY;
        double z = explosion.explosionZ;
        for (Object watcher : world.playerEntities)
        {
            if (watcher instanceof EntityPlayerMP && ((EntityPlayerMP) watcher).getDistanceSq(x, y, z) < 4096.0D)
            {
                Vec3 push = (Vec3) explosion.func_77277_b().get(watcher);
                ((EntityPlayerMP) watcher).playerNetServerHandler.sendPacket(new S27PacketExplosion(x, y, z, size, explosion.affectedBlockPositions, push));
            }
        }
    }

    /** A lightning bolt sets fire around it and hurts everything within three blocks. */
    public static void strike(Entity thrower, World world, double x, double y, double z)
    {
        if (mayPlace(thrower, world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z)) && mayHarmAround(thrower, world, x, y, z, 9))
        {
            world.addWeatherEffect(new EntityLightningBolt(world, x, y, z));
        }
    }
}
