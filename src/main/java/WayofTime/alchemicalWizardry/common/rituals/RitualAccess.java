package WayofTime.alchemicalWizardry.common.rituals;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.rituals.IMasterRitualStone;
import WayofTime.alchemicalWizardry.api.tile.IBloodAltar;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;

/** What a ritual may reach on behalf of its owner. */
public final class RitualAccess
{
    private RitualAccess()
    {
    }

    public static EntityPlayer owner(IMasterRitualStone ritualStone)
    {
        return ClaimGuard.owner(ritualStone.getWorld(), ritualStone.getOwner());
    }

    /** The inventory at this place, null if there is none, its chunk is not loaded or the owner may not open it. */
    public static IInventory inventory(EntityPlayer owner, World world, int x, int y, int z)
    {
        if (!world.blockExists(x, y, z))
        {
            return null;
        }

        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof IInventory && ClaimGuard.canTouch(owner, world, x, y, z) ? (IInventory) tile : null;
    }

    /** May the owner take or use an entity that nobody owns, a dropped item or an orb: decided by the place it lies in. */
    public static boolean canTake(EntityPlayer owner, Entity entity)
    {
        return ClaimGuard.canTouch(owner, entity.worldObj, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY), MathHelper.floor_double(entity.posZ));
    }

    /**
     * May the ritual push or throw an entity, which harms nobody by itself: anyone the owner may hit, and anyone who stands where the owner
     * may build. So a lift or an expulsion works in its own claim with pvp off and does nothing in the claim of a neighbour.
     */
    public static boolean canMove(EntityPlayer owner, Entity entity)
    {
        return ClaimGuard.canHarm(owner, entity) || canTake(owner, entity);
    }

    /** Turns dry soil into wet farmland if the owner may change it. */
    public static boolean hydrateSoil(EntityPlayer owner, World world, int x, int y, int z)
    {
        Block block = world.getBlock(x, y, z);
        if (block != Blocks.dirt && block != Blocks.grass && (block != Blocks.farmland || world.getBlockMetadata(x, y, z) != 0))
        {
            return false;
        }

        // covered farmland turns back into dirt at once
        return !world.getBlock(x, y + 1, z).getMaterial().isSolid() && ClaimGuard.canTouch(owner, world, x, y, z) && SpellHelper.hydrateSoil(world, x, y, z);
    }

    /** For {@link WayofTime.alchemicalWizardry.api.rituals.RitualEffect#getObstacle} of the rituals that fill an altar. */
    static String lackOfAltar(IMasterRitualStone stone)
    {
        return findAltar(stone.getWorld(), stone.getXCoord(), stone.getYCoord(), stone.getZCoord()) == null ? "message.ritualstate.noaltar" : null;
    }

    /** For the rituals that work with the inventory on the stone. */
    static String lackOfChest(IMasterRitualStone stone)
    {
        return inventory(owner(stone), stone.getWorld(), stone.getXCoord(), stone.getYCoord() + 1, stone.getZCoord()) == null ? "message.ritualstate.nochest" : null;
    }

    /** The altar around the stone, 5 blocks to the sides and 10 up and down. */
    public static IBloodAltar findAltar(World world, int x, int y, int z)
    {
        TileEntity altar = null;

        for (int chunkX = (x - 5) >> 4; chunkX <= (x + 5) >> 4; chunkX++)
        {
            for (int chunkZ = (z - 5) >> 4; chunkZ <= (z + 5) >> 4; chunkZ++)
            {
                if (!world.blockExists(chunkX << 4, y, chunkZ << 4))
                {
                    continue;
                }

                for (Object found : world.getChunkFromChunkCoords(chunkX, chunkZ).chunkTileEntityMap.values())
                {
                    TileEntity tile = (TileEntity) found;
                    if (tile instanceof IBloodAltar && !tile.isInvalid() && Math.abs(tile.xCoord - x) <= 5 && Math.abs(tile.zCoord - z) <= 5 && Math.abs(tile.yCoord - y) <= 10
                            && (altar == null || isFurther(tile, altar)))
                    {
                        altar = tile;
                    }
                }
            }
        }

        return (IBloodAltar) altar;
    }

    /** Of several altars the last one by x, z, y is used. */
    private static boolean isFurther(TileEntity tile, TileEntity than)
    {
        if (tile.xCoord != than.xCoord) return tile.xCoord > than.xCoord;
        if (tile.zCoord != than.zCoord) return tile.zCoord > than.zCoord;
        return tile.yCoord > than.yCoord;
    }

    public static void drop(World world, double x, double y, double z, ItemStack stack)
    {
        if (stack != null && stack.stackSize > 0)
        {
            world.spawnEntityInWorld(new EntityItem(world, x, y, z, stack));
        }
    }

    /** Lightning that is only seen and heard: a real bolt burns blocks and strikes everything around, whoever it belongs to. */
    public static void showLightning(World world, double x, double y, double z)
    {
        if (world.isRemote)
        {
            return;
        }

        // the constructor sets fire where the bolt appears, below the world there is nothing to burn
        EntityLightningBolt bolt = new EntityLightningBolt(world, x, -64, z);
        bolt.setPosition(x, y, z);
        MinecraftServer.getServer().getConfigurationManager().sendToAllNear(x, y, z, 512.0D, world.provider.dimensionId, new S2CPacketSpawnGlobalEntity(bolt));
    }
}
