package WayofTime.alchemicalWizardry.api.harvest;

import WayofTime.alchemicalWizardry.common.harvest.ClaimedHarvestHandler;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class HarvestRegistry
{
    public static List<IHarvestHandler> handlerList = new ArrayList();

    public static void registerHarvestHandler(IHarvestHandler handler)
    {
        handlerList.add(handler);
    }

    public static boolean harvestBlock(World world, int xCoord, int yCoord, int zCoord)
    {
        Block block = world.getBlock(xCoord, yCoord, zCoord);
        int meta = world.getBlockMetadata(xCoord, yCoord, zCoord);

        for (IHarvestHandler handler : handlerList)
        {
            if (handler.harvestAndPlant(world, xCoord, yCoord, zCoord, block, meta))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Harvests only what the player may break: a ritual or a machine names its owner here.
     */
    public static boolean harvestBlock(World world, int xCoord, int yCoord, int zCoord, EntityPlayer harvester)
    {
        Block block = world.getBlock(xCoord, yCoord, zCoord);

        if (harvester == null || block.isAir(world, xCoord, yCoord, zCoord))
        {
            return false;
        }

        int meta = world.getBlockMetadata(xCoord, yCoord, zCoord);

        for (IHarvestHandler handler : handlerList)
        {
            if (handler instanceof ClaimedHarvestHandler)
            {
                if (((ClaimedHarvestHandler) handler).harvestAndPlant(world, xCoord, yCoord, zCoord, block, meta, harvester))
                {
                    return true;
                }
            } else if (ClaimGuard.canTouch(harvester, world, xCoord, yCoord, zCoord) && handler.harvestAndPlant(world, xCoord, yCoord, zCoord, block, meta))
            {
                return true;
            }
        }

        return false;
    }
}
