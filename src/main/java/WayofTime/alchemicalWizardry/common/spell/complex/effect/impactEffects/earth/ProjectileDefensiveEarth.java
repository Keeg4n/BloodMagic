package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ProjectileDefensiveEarth extends ProjectileImpactEffect
{
    public ProjectileDefensiveEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onEntityImpact(Entity mop, Entity proj)
    {

    }

    @Override
    public void onTileImpact(World world, MovingObjectPosition mop)
    {
        for (int[] at : SpellArea.bigCube(this.powerUpgrades))
        {
            int x = mop.blockX + at[0];
            int y = mop.blockY + at[1];
            int z = mop.blockZ + at[2];
            Block block = world.getBlock(x, y, z);

            if ((block == Blocks.stone || block == Blocks.cobblestone || block == Blocks.gravel) && world.rand.nextFloat() < 0.61f + 0.13f * this.potencyUpgrades)
            {
                SpellHelper.smashBlock(world, x, y, z, 0);
            }
        }
    }
}
