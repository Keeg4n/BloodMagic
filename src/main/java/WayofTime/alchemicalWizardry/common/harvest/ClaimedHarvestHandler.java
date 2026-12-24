package WayofTime.alchemicalWizardry.common.harvest;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.harvest.IHarvestHandler;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;

/** A handler that asks the claims once the plant is known to be ripe and right before it is cut. */
public abstract class ClaimedHarvestHandler implements IHarvestHandler
{
    /**
     * @param harvester the player who answers for the harvest, null if the caller has checked the place already
     * @return true if successfully harvested, false if not
     */
    public abstract boolean harvestAndPlant(World world, int xCoord, int yCoord, int zCoord, Block block, int meta, EntityPlayer harvester);

    @Override
    public boolean harvestAndPlant(World world, int xCoord, int yCoord, int zCoord, Block block, int meta)
    {
        return this.harvestAndPlant(world, xCoord, yCoord, zCoord, block, meta, null);
    }

    protected boolean mayHarvest(EntityPlayer harvester, World world, int xCoord, int yCoord, int zCoord)
    {
        return harvester == null || ClaimGuard.canTouch(harvester, world, xCoord, yCoord, zCoord);
    }
}
