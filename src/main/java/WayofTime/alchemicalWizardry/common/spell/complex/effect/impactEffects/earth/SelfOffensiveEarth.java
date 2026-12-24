package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class SelfOffensiveEarth extends SelfSpellEffect
{
    public SelfOffensiveEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        Vec3 feet = SpellHelper.getEntityBlockVector(player);
        int count = SpellLevels.pick(Math.max(this.powerUpgrades, this.potencyUpgrades), 1, 3, 5, 9);

        for (int[] at : SpellGuard.nearestFirst(1, 0, 0).subList(0, count))
        {
            SpellHelper.smashBlock(world, (int) feet.xCoord + at[0], (int) feet.yCoord - 1, (int) feet.zCoord + at[2], 0);
        }
    }
}
