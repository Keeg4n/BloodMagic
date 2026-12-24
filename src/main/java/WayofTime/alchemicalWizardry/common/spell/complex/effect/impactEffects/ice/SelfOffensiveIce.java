package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class SelfOffensiveIce extends SelfSpellEffect
{
    public SelfOffensiveIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        List<Entity> entities = SpellHelper.getEntitiesInRange(world, player.posX, player.posY, player.posZ, this.powerUpgrades + 1, 0.5 * this.powerUpgrades + 1);
        int left = this.powerUpgrades + 1;

        for (Entity entity : entities)
        {
            if (left > 0 && entity instanceof EntityLivingBase && !entity.equals(player) && SpellGuard.mayAffect(entity))
            {
                boolean weak = entity instanceof EntityPlayer;
                ((EntityLivingBase) entity).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, weak ? 40 : 60 * (1 + this.powerUpgrades), weak ? 0 : this.potencyUpgrades));
                left--;
            }
        }
    }
}
