package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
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
        int horizRadius = this.powerUpgrades + 1;
        int vertRadius = this.potencyUpgrades;

        int posX = mop.blockX;
        int posY = mop.blockY;
        int posZ = mop.blockZ;

        for (int[] at : SpellGuard.nearestFirst(horizRadius, 0, 0))
        {
            int i = at[0];
            int k = at[2];

            for (int j = -vertRadius; j <= vertRadius; j++)
            {
                SpellHelper.freezeWaterWithSpell(world, posX + i, posY + j, posZ + k);

                if (world.isAirBlock(posX + i, posY + j, posZ + k) && !world.isAirBlock(posX + i, posY + j - 1, posZ + k) && SpellGuard.mayChange(world, posX + i, posY + j, posZ + k))
                {
                    world.setBlock(posX + i, posY + j, posZ + k, Blocks.snow);
                }
            }
        }
    }
}
