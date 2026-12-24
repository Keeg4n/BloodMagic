package WayofTime.alchemicalWizardry.common.harvest;

import WayofTime.alchemicalWizardry.api.harvest.ClaimedHarvestHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class CactusReedHarvestHandler extends ClaimedHarvestHandler
{
    public boolean canHandleBlock(Block block)
    {
        return block == Blocks.reeds || block == Blocks.cactus;
    }

    @Override
    public boolean harvestAndPlant(World world, int xCoord, int yCoord, int zCoord, Block block, int meta, EntityPlayer harvester)
    {
        if (!this.canHandleBlock(block))
        {
            return false;
        }

        if (world.getBlock(xCoord, yCoord - 1, zCoord) != block || world.getBlock(xCoord, yCoord - 2, zCoord) != block || !this.mayHarvest(harvester, world, xCoord, yCoord, zCoord))
        {
            return false;
        }

        world.func_147480_a(xCoord, yCoord, zCoord, true);

        return true;
    }
}