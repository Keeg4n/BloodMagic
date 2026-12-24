package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.api.spell.ExtrapolatedMeleeEntityEffect;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeOffensiveIce extends ExtrapolatedMeleeEntityEffect
{
    public MeleeOffensiveIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setMaxNumberHit(1 + potency);
        this.setRadius(2);
        this.setRange(3);
    }

    @Override
    protected boolean entityEffect(World world, Entity entity, EntityPlayer player)
    {
        if (!(entity instanceof EntityLiving))
        {
            return false;
        }
        entity.motionY = 0.3 * this.powerUpgrades + 0.90;
        entity.fallDistance = 0.0f;
        SpellHelper.showParticles(world, "snowshovel", entity.posX, entity.posY + entity.height / 2, entity.posZ, 30, 0.4, 0.05);
        return true;
    }
}
