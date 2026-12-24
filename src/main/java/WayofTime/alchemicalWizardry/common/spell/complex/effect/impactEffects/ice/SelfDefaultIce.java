package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class SelfDefaultIce extends SelfSpellEffect
{
    public SelfDefaultIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        SpellHelper.setPlayerSpeedFromServer(player, player.motionX, speedForHeight(SpellLevels.pick(this.powerUpgrades, 8, 20, 40, 80)), player.motionZ);
        SpellHelper.showParticles(world, "snowshovel", player.posX, player.posY + 0.5, player.posZ, 60, 0.6, 0.05);
        player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionFeatherFall.id, 20 * SpellLevels.pick(this.powerUpgrades, 5, 8, 11, 16), 0));
        player.fallDistance = 0.0f;
    }

    /** The speed that carries a player so many blocks up: every tick it loses 0.08 and two percent. */
    private static double speedForHeight(double height)
    {
        double speed = 0.4;
        while (true)
        {
            double risen = 0;
            for (double v = speed; v > 0; v = (v - 0.08) * 0.98)
            {
                risen += v;
            }
            if (risen >= height)
            {
                return speed;
            }
            speed += 0.02;
        }
    }
}
