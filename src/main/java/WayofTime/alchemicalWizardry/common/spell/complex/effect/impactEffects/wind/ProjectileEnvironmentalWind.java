package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.api.spell.EntitySpellProjectile;
import WayofTime.alchemicalWizardry.api.spell.ProjectileUpdateEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;

public class ProjectileEnvironmentalWind extends ProjectileUpdateEffect
{
    public ProjectileEnvironmentalWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onUpdateEffect(Entity projectile)
    {
        Entity shooter = projectile instanceof EntitySpellProjectile ? ((EntitySpellProjectile) projectile).shootingEntity : null;
        if (!(shooter instanceof EntityPlayer))
        {
            return;
        }

        String name = shooter.getCommandSenderName();
        List<EntityItem> items = SpellHelper.getItemsInRange(projectile.worldObj, projectile.posX, projectile.posY, projectile.posZ, this.powerUpgrades + 1, this.potencyUpgrades + 1);
        for (EntityItem item : items)
        {
            //Only what the shooter has thrown or what has dropped from a mob killed by them
            if (name.equals(item.func_145800_j()) || name.equals(item.getEntityData().getString("BM:KilledBy")))
            {
                SpellGuard.pullItem((EntityPlayer) shooter, item);
            }
        }
    }
}
