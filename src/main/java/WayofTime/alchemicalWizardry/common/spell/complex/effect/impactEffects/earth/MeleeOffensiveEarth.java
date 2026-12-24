package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeOffensiveEarth extends MeleeSpellCenteredWorldEffect
{
    public MeleeOffensiveEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(Math.min(3 * power + 2, 10));
    }

    @Override
    public void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ)
    {
        double price = SpellLevels.price(5, this.costUpgrades);
        for (int[] at : SpellArea.bigCube(this.potencyUpgrades))
        {
            SpellHelper.smashBlock(world, posX + at[0], posY + at[1], posZ + at[2], price);
        }
    }
}
