package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.ProjectileUpdateEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

public class ProjectileEnvironmentalFire extends ProjectileUpdateEffect
{
    private int evaporated;

    public ProjectileEnvironmentalFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onUpdateEffect(Entity projectile)
    {
        Vec3 posVec = SpellHelper.getEntityBlockVector(projectile);
        int horizRange = SpellLevels.pick(this.powerUpgrades, 1, 1, 2, 3);
        int vertRange = SpellLevels.pick(this.powerUpgrades, 0, 1, 1, 2);
        int limit = 50 + 50 * Math.min(3, this.powerUpgrades);

        for (int[] at : SpellGuard.nearestFirst(horizRange, -vertRange, vertRange))
        {
            if (evaporated >= limit)
            {
                return;
            }
            if (SpellHelper.evaporateWaterBlock(projectile.worldObj, (int) posVec.xCoord + at[0], (int) posVec.yCoord + at[1], (int) posVec.zCoord + at[2], 0))
            {
                evaporated++;
            }
        }
    }
}
