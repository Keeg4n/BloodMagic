package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class SelfEnvironmentalWind extends SelfSpellEffect
{
    public SelfEnvironmentalWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        double radius = 1.5d * this.potencyUpgrades + 1;
        double posY = player.posY - 0.7d;
        double speed = SpellLevels.pick(this.powerUpgrades, 0.6, 0.9, 1.2, 1.5);

        List<Entity> entities = SpellHelper.getEntitiesInRange(world, player.posX, posY, player.posZ, radius, radius);
        for (Entity entity : entities)
        {
            if (entity instanceof IMob && entity instanceof EntityLivingBase)
            {
                double dist = Math.max(0.1d, entity.getDistance(player.posX, posY, player.posZ));
                entity.motionX = speed * (entity.posX - player.posX) / dist;
                entity.motionY = speed * (entity.posY - posY) / dist;
                entity.motionZ = speed * (entity.posZ - player.posZ) / dist;
            }
        }
    }
}
