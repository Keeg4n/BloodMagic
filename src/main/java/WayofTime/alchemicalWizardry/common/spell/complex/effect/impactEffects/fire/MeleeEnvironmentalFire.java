package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeEnvironmentalFire extends MeleeSpellCenteredWorldEffect
{
    public MeleeEnvironmentalFire(int power, int potency, int cost)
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

            SpellHelper.evaporateWaterBlock(world, posX + i, posY + j, posZ + k);
        }
    }
}
