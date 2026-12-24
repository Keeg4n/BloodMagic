package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.EntitySpellProjectile;
import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ProjectileOffensiveFire extends ProjectileImpactEffect
{
    public ProjectileOffensiveFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onEntityImpact(Entity mop, Entity proj)
    {
        if (!((EntitySpellProjectile) proj).isHitAccepted())
        {
            return;
        }

        int seconds = 3 + 2 * this.potencyUpgrades;
        double radius = SpellLevels.pick(this.powerUpgrades, 0.5, 1, 1.5, 2);
        mop.setFire(seconds);
        SpellHelper.showParticles(mop.worldObj, "flame", mop.posX, mop.posY + mop.height / 2, mop.posZ, 40, radius / 2, 0.02);

        List<Entity> entities = SpellHelper.getEntitiesInRange(mop.worldObj, mop.posX, mop.posY + 0.5, mop.posZ, radius, radius);
        for (Entity entity : entities)
        {
            if (entity != mop && entity instanceof EntityLiving && SpellGuard.mayAffect(entity))
            {
                entity.setFire(seconds);
            }
        }
    }

    @Override
    public void onTileImpact(World world, MovingObjectPosition mop)
    {

    }
}
