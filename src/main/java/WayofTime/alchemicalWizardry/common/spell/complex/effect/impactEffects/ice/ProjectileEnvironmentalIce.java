package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.api.spell.ProjectileUpdateEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

public class ProjectileEnvironmentalIce extends ProjectileUpdateEffect
{
    private int frozen;

    public ProjectileEnvironmentalIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onUpdateEffect(Entity projectile)
    {
        Vec3 posVec = SpellHelper.getEntityBlockVector(projectile);
        int horizRange = SpellLevels.pick(this.powerUpgrades, 1, 1, 2, 2);
        int vertRange = Math.min(3, this.potencyUpgrades) + 1;
        int limit = SpellLevels.pick(this.powerUpgrades, 12, 24, 40, 200);

        for (int[] at : SpellGuard.nearestFirst(horizRange, -vertRange, 0))
        {
            if (frozen >= limit)
            {
                return;
            }
            if (SpellHelper.freezeWaterWithSpell(projectile.worldObj, (int) posVec.xCoord + at[0], (int) posVec.yCoord + at[1], (int) posVec.zCoord + at[2]))
            {
                frozen++;
            }
        }
    }
}
