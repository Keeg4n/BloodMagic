package WayofTime.alchemicalWizardry.common.protection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fluids.IFluidBlock;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.spell.SpellSettings;

/**
 * {@link ClaimGuard} for spells. The effects of a complex spell do not all know who cast it, so the one working right now is kept here
 * together with the number of blocks it may still change. Without a cast everything is refused.
 */
public final class SpellGuard
{
    /** After so many refused blocks the spell stops asking: every question is an event for the region plugins. */
    private static final int MAX_REFUSALS = 128;
    private static final Map<UUID, Integer> LAST_CAST = new HashMap<UUID, Integer>();
    private static Cast current;

    private SpellGuard()
    {
    }

    /** One cast of a complex spell, one flight of its projectile or one block broken by its tool. */
    public static final class Cast
    {
        private final EntityPlayer caster;
        private int blocksLeft;
        private int refusalsLeft = MAX_REFUSALS;

        public Cast(EntityPlayer caster, int blocksChanged)
        {
            this.caster = caster;
            this.blocksLeft = SpellSettings.maxBlocksPerCast > 0 ? SpellSettings.maxBlocksPerCast - blocksChanged : Integer.MAX_VALUE;
        }

        public Cast(EntityPlayer caster)
        {
            this(caster, 0);
        }

        /** For the projectile, which continues after its chunk was unloaded. */
        public int getBlocksChanged()
        {
            return SpellSettings.maxBlocksPerCast > 0 ? SpellSettings.maxBlocksPerCast - this.blocksLeft : 0;
        }
    }

    /** Makes this cast the working one. The returned one has to be given back in finally. Server thread only. */
    public static Cast enter(Cast cast)
    {
        Cast last = current;
        current = cast;
        return last;
    }

    /**
     * May the working spell change this block, asked right before the change. Blocks with a tile entity and unbreakable ones never, others if
     * the caster may do it by hand and the cast has not used up its blocks.
     */
    public static boolean mayChange(World world, int x, int y, int z)
    {
        Cast cast = world.isRemote ? null : current;
        if (cast == null || cast.blocksLeft <= 0 || cast.refusalsLeft <= 0 || y < 0 || y >= world.getHeight() || !world.blockExists(x, y, z))
        {
            return false;
        }

        Block block = world.getBlock(x, y, z);
        boolean empty = block.isAir(world, x, y, z) || block instanceof BlockLiquid || block instanceof IFluidBlock;
        if (!empty && (block.getBlockHardness(world, x, y, z) < 0 || block.hasTileEntity(world.getBlockMetadata(x, y, z))))
        {
            return false;
        }

        if (empty ? ClaimGuard.canPlace(cast.caster, world, x, y, z) : ClaimGuard.canBreak(cast.caster, world, x, y, z))
        {
            cast.blocksLeft--;
            return true;
        }

        cast.refusalsLeft--;
        return false;
    }

    /** May the working spell push, hurt or put an effect on this entity. */
    public static boolean mayAffect(Entity entity)
    {
        return current != null && canAffect(current.caster, entity);
    }

    /** {@link ClaimGuard#canHarm} that also asks about item frames, carts, items and other things lying in a region. */
    public static boolean canAffect(EntityPlayer player, Entity entity)
    {
        if (entity.worldObj.isRemote)
        {
            return false;
        }
        return entity instanceof EntityLivingBase ? ClaimGuard.canHarm(player, entity) : canTouch(player, entity);
    }

    private static boolean canTouch(EntityPlayer player, Entity entity)
    {
        return ClaimGuard.canTouch(player, entity.worldObj, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY), MathHelper.floor_double(entity.posZ));
    }

    /**
     * Pulls a lying item into the player's inventory. An item with a long pickup delay is somebody's display and not loot.
     */
    public static void pullItem(EntityPlayer player, EntityItem item)
    {
        ItemStack stack = item.isDead ? null : item.getEntityItem();
        if (item.worldObj.isRemote || stack == null || stack.stackSize <= 0 || item.delayBeforeCanPickup > 40 || !canTouch(player, item))
        {
            return;
        }
        item.delayBeforeCanPickup = 0;
        item.onCollideWithPlayer(player);
    }

    /** False while the player has to wait for the next complex spell. */
    public static boolean startCooldown(EntityPlayer player)
    {
        int now = MinecraftServer.getServer().getTickCounter();
        Integer last = LAST_CAST.get(player.getUniqueID());
        if (last != null && now >= last && now - last < SpellSettings.cooldownTicks)
        {
            return false;
        }
        if (LAST_CAST.size() > 1024)
        {
            LAST_CAST.clear();
        }
        LAST_CAST.put(player.getUniqueID(), now);
        return true;
    }

    /** Takes the LP of a complex spell. Without enough LP nothing is taken and there is no spell, unless the config lets health pay. */
    public static boolean pay(ItemStack stack, EntityPlayer player, int cost)
    {
        if (cost <= 0)
        {
            return true;
        }
        if (!SpellSettings.payWithHealth && !player.capabilities.isCreativeMode && SoulNetworkHandler.getCurrentEssence(SoulNetworkHandler.getOwnerName(stack)) < cost)
        {
            player.addChatMessage(new ChatComponentTranslation("message.complexspell.nolp", cost));
            return false;
        }
        return SoulNetworkHandler.syphonAndDamageFromNetwork(stack, player, cost);
    }

    /** All offsets of a box, the nearest to its centre column first: a spell that runs out of blocks leaves a hole and not a slice. */
    public static List<int[]> nearestFirst(int horizontal, int minY, int maxY)
    {
        return nearestFirst(-horizontal, horizontal, minY, maxY, -horizontal, horizontal);
    }

    public static List<int[]> nearestFirst(int minX, int maxX, int minY, int maxY, int minZ, int maxZ)
    {
        List<int[]> offsets = new ArrayList<int[]>();
        for (int i = minX; i <= maxX; i++)
        {
            for (int j = minY; j <= maxY; j++)
            {
                for (int k = minZ; k <= maxZ; k++)
                {
                    offsets.add(new int[]{i, j, k});
                }
            }
        }
        Collections.sort(offsets, new Comparator<int[]>()
        {
            @Override
            public int compare(int[] a, int[] b)
            {
                return Integer.compare(a[0] * a[0] + a[1] * a[1] + a[2] * a[2], b[0] * b[0] + b[1] * b[1] + b[2] * b[2]);
            }
        });
        return offsets;
    }

    //The simple spells and their projectiles. The projectiles are also thrown by mobs: a mob without a player behind it keeps doing its
    //damage and changes blocks only if the mobGriefing rule lets it, a projectile that has lost its thrower does nothing.

    public static boolean mayHarm(Entity thrower, Entity victim)
    {
        EntityPlayer player = ClaimGuard.playerOf(thrower);
        return player == null ? thrower != null : canAffect(player, victim);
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
        if (breaksBlocks)
        {
            for (Iterator iterator = explosion.affectedBlockPositions.iterator(); iterator.hasNext(); )
            {
                ChunkPosition pos = (ChunkPosition) iterator.next();
                if (!world.isAirBlock(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ) && !ClaimGuard.canBreak(player, world, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ))
                {
                    iterator.remove();
                }
            }
        } else
        {
            explosion.affectedBlockPositions.clear();
        }
        explosion.doExplosionB(false);

        for (Object watcher : world.playerEntities)
        {
            if (watcher instanceof EntityPlayerMP && ((EntityPlayerMP) watcher).getDistanceSq(x, y, z) < 4096.0D)
            {
                ((EntityPlayerMP) watcher).playerNetServerHandler.sendPacket(new S27PacketExplosion(x, y, z, size, explosion.affectedBlockPositions, (Vec3) explosion.func_77277_b().get(watcher)));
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
