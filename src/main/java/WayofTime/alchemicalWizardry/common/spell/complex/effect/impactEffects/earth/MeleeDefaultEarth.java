package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeDefaultEarth extends MeleeSpellCenteredWorldEffect
{
    /** Falling blocks in one world, each of them is an entity. */
    private static final int MAX_FALLING = 256;

    public MeleeDefaultEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(Math.min(3 * power + 2, 10));
    }

    @Override
    public void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ)
    {
        int falling = 0;
        for (Object entity : world.loadedEntityList)
        {
            if (entity instanceof EntityFallingBlock)
            {
                falling++;
            }
        }

        for (int[] at : SpellLevels.bigCube(this.potencyUpgrades))
        {
            int x = posX + at[0];
            int y = posY + at[1];
            int z = posZ + at[2];
            Block block = world.getBlock(x, y, z);

            if (falling >= MAX_FALLING)
            {
                return;
            }
            if (!world.isAirBlock(x, y, z) && !SpellHelper.isBlockFluid(block) && block.getBlockHardness(world, x, y, z) <= 5 && SpellGuard.mayChange(world, x, y, z))
            {
                world.spawnEntityInWorld(new EntityFallingBlock(world, x + 0.5f, y + 0.5f, z + 0.5f, block, world.getBlockMetadata(x, y, z)));
                falling++;
            }
        }
    }
}
