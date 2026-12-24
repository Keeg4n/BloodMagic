package WayofTime.alchemicalWizardry.common.rituals;

import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.rituals.IMasterRitualStone;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;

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
