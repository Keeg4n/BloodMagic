package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellFlight;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class SelfOffensiveWind extends SelfSpellEffect
{
    public SelfOffensiveWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        SpellFlight.toggle(player, SpellGuard.getPayer(), SpellLevels.pick(this.powerUpgrades, 10, 30, 60, SpellFlight.ENDLESS), SpellLevels.price(100, this.costUpgrades));
    }
}
