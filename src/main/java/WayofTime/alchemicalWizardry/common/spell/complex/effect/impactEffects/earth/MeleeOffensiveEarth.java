package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeOffensiveEarth extends MeleeSpellCenteredWorldEffect
{
    public MeleeOffensiveEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(3 * power + 2);
    }

    @Override
    public void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ)
    {
        int radius = this.potencyUpgrades;

        for (int[] at : SpellGuard.nearestFirst(radius, -radius, radius))
        {
            int i = at[0];
            int j = at[1];
            int k = at[2];

            SpellHelper.smashBlock(world, posX + i, posY + j, posZ + k);
        }
    }
}
