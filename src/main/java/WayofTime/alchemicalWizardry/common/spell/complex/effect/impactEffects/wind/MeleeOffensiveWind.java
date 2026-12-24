package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.api.spell.ExtrapolatedMeleeEntityEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeOffensiveWind extends ExtrapolatedMeleeEntityEffect
{
    public MeleeOffensiveWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(3 + 0.3f * potency);
        this.setRadius(2 + 0.3f * potency);
        this.setMaxNumberHit(SpellLevels.pick(potency, 1, 1, 2, 3));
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
        double speed = SpellLevels.pick(this.powerUpgrades, 1, 1.35, 1.7, 2);
        entity.motionX = speed * (entity.posX - player.posX) / dist;
        entity.motionY = speed * (entity.posY - player.posY + 0.5f) / dist;
        entity.motionZ = speed * (entity.posZ - player.posZ) / dist;
        return true;
    }
}
