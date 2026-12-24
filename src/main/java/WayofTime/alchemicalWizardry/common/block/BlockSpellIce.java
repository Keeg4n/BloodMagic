package WayofTime.alchemicalWizardry.common.block;

import java.util.Random;

import net.minecraft.block.BlockIce;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Ice of the complex spells: disappears by itself, never leaves water and cannot be collected.
 */
public class BlockSpellIce extends BlockIce
{
    /** Metadata: how long the ice stays. */
    public static final int SHORT = 0;
    public static final int LONG = 1;

    public BlockSpellIce()
    {
        super();
        this.setTickRandomly(false);
        this.setHardness(0.5F);
        this.setLightOpacity(3);
        this.setStepSound(soundTypeGlass);
        this.setBlockName("blockSpellIce");
        this.setBlockTextureName("ice");
        this.setCreativeTab(null);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z)
    {
        super.onBlockAdded(world, x, y, z);
        world.scheduleBlockUpdate(x, y, z, this, world.getBlockMetadata(x, y, z) == LONG ? 1200 : 600);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random)
    {
        world.setBlockToAir(x, y, z);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta)
    {
        world.setBlockToAir(x, y, z);
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta)
    {
        return false;
    }
}
