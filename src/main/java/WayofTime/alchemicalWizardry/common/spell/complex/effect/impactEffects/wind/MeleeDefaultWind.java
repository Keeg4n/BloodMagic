package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.api.spell.ExtrapolatedMeleeEntityEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeDefaultWind extends ExtrapolatedMeleeEntityEffect
{
    public MeleeDefaultWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(Math.min(4 + potency, 7));
        this.setRadius(Math.min(4 + 1.4f * potency, 8));
        this.setMaxNumberHit(potency + 1);
    }

    @Override
    protected boolean entityEffect(World world, Entity entity, EntityPlayer player)
    {
        if (!(entity instanceof IMob) || !(entity instanceof EntityLivingBase))
        {
            return false;
        }
        double dist = entity.getDistanceToEntity(player);
        if (dist < 0.1d)
        {
            return false;
        }
        double speed = -SpellLevels.pick(this.powerUpgrades, 0.5, 0.85, 1.2, 1.5);
        entity.motionX = speed * (entity.posX - player.posX) / dist;
        entity.motionY = speed * (entity.posY - player.posY) / dist;
        entity.motionZ = speed * (entity.posZ - player.posZ) / dist;
        return true;
    }
}
