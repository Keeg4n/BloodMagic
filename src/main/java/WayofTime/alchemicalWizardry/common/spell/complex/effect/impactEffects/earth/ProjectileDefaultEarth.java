package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.api.spell.SpellSettings;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ProjectileDefaultEarth extends ProjectileImpactEffect
{
    public ProjectileDefaultEarth(int power, int potency, int cost)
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
        for (int[] at : SpellLevels.smallCube(this.powerUpgrades))
        {
            int x = mop.blockX + at[0];
            int y = mop.blockY + at[1];
            int z = mop.blockZ + at[2];

            if (SpellSettings.isNatural(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z)) && SpellGuard.mayChange(world, x, y, z))
            {
                world.func_147480_a(x, y, z, false);
            }
        }
    }
}
