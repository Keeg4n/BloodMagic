package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ProjectileDefensiveIce extends ProjectileImpactEffect
{
    public ProjectileDefensiveIce(int power, int potency, int cost)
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
        int radius = Math.min(3, this.powerUpgrades);
        int height = Math.min(1, this.potencyUpgrades);
        int limit = 25 * (Math.min(3, this.potencyUpgrades) + 1);
        int changed = 0;

        for (int[] at : SpellArea.nearestFirst(radius, 0, 0))
        {
            int x = mop.blockX + at[0];
            int z = mop.blockZ + at[2];

            for (int y = mop.blockY - height; y <= mop.blockY + height + 1 && changed < limit; y++)
            {
                if (SpellHelper.freezeWaterWithSpell(world, x, y, z))
                {
                    changed++;
                }
                else if (world.isAirBlock(x, y, z) && Blocks.snow_layer.canPlaceBlockAt(world, x, y, z) && SpellGuard.mayChange(world, x, y, z))
                {
                    world.setBlock(x, y, z, Blocks.snow_layer);
                    changed++;
                }
            }
        }
    }
}
