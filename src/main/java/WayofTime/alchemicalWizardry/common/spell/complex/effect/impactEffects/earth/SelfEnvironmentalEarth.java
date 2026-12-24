package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class SelfEnvironmentalEarth extends SelfSpellEffect
{
    public SelfEnvironmentalEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        double radius = SpellLevels.pick(this.powerUpgrades, 1.5, 3, 4.5, 6);
        int duration = SpellLevels.pick(this.powerUpgrades, 60, 100, 150, 200);

        List<Entity> entities = SpellHelper.getEntitiesInRange(world, player.posX, player.posY, player.posZ, radius, radius);
        for (Entity entity : entities)
        {
            if (entity instanceof EntityLivingBase && !entity.equals(player) && SpellGuard.mayAffect(entity))
            {
                boolean weak = entity instanceof EntityPlayer;
                ((EntityLivingBase) entity).addPotionEffect(new PotionEffect(Potion.weakness.id, weak ? 60 : duration, weak ? 0 : this.potencyUpgrades));
            }
        }
    }
}
