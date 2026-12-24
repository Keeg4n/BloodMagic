package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class MeleeEnvironmentalWind extends MeleeSpellCenteredWorldEffect
{
    public MeleeEnvironmentalWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(SpellLevels.pick(power, 3, 5, 8, 10));
    }

    @Override
    public void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ)
    {
        int radius = SpellLevels.pick(this.potencyUpgrades, 2, 4, 6, 8);
        int left = 64;
        for (EntityItem item : SpellHelper.getItemsInRange(world, posX + 0.5, posY + 0.5, posZ + 0.5, radius, radius))
        {
            if (left-- <= 0)
            {
                return;
            }
            SpellGuard.pullItem(player, item);
        }
    }
}
