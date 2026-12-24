package WayofTime.alchemicalWizardry.common.harvest;

import WayofTime.alchemicalWizardry.api.harvest.ClaimedHarvestHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class GourdHarvestHandler extends ClaimedHarvestHandler
{
    public boolean canHandleBlock(Block block)
    {
        return block == Blocks.melon_block || block == Blocks.pumpkin;
    }

    @Override
    public boolean harvestAndPlant(World world, int xCoord, int yCoord, int zCoord, Block block, int meta, EntityPlayer harvester)
    {
        if (!this.canHandleBlock(block) || !this.mayHarvest(harvester, world, xCoord, yCoord, zCoord))
        {
            return false;
        }
        world.func_147480_a(xCoord, yCoord, zCoord, true);
        return true;
    }
}