package WayofTime.alchemicalWizardry.common.block;

import java.util.Random;

import net.minecraft.block.BlockFire;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Fire of the complex spells: burns ten seconds, does not spread and does not burn blocks.
 */
public class BlockSpellFire extends BlockFire
{
    public BlockSpellFire()
    {
        super();
        this.setTickRandomly(false);
        this.setHardness(0.0F);
        this.setLightLevel(1.0F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("blockSpellFire");
        this.setBlockTextureName("fire");
        this.disableStats();
        this.setCreativeTab(null);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z)
    {
        world.scheduleBlockUpdate(x, y, z, this, 200);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random)
    {
        world.setBlockToAir(x, y, z);
    }

    @Override
    public boolean isBurning(IBlockAccess world, int x, int y, int z)
    {
        return true;
    }
}
