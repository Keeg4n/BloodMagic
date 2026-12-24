package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.EntitySpellProjectile;
import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ProjectileDefaultFire extends ProjectileImpactEffect
{
    public ProjectileDefaultFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onEntityImpact(Entity mop, Entity proj)
    {
        if (((EntitySpellProjectile) proj).isHitAccepted())
        {
            mop.setFire(3);
        }
    }

    @Override
    public void onTileImpact(World world, MovingObjectPosition mop)
    {

    }
}
