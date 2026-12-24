package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ProjectileOffensiveEarth extends ProjectileImpactEffect
{
    public ProjectileOffensiveEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onEntityImpact(Entity mop, Entity proj)
    {
        if (mop instanceof EntityLiving)
        {
            int duration = 20 * (3 + Math.min(3, this.powerUpgrades));
            ((EntityLiving) mop).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, duration, 10));
            ((EntityLiving) mop).addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionHeavyHeart.id, duration, this.potencyUpgrades));
        }
    }

    @Override
    public void onTileImpact(World world, MovingObjectPosition mop)
    {

    }
}
