package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class SelfDefaultEarth extends SelfSpellEffect
{
    public SelfDefaultEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        int depth = SpellLevels.pick(Math.max(this.powerUpgrades, this.potencyUpgrades), 2, 3, 4, 5);
        Vec3 feet = SpellHelper.getEntityBlockVector(player);
        int x = (int) feet.xCoord;
        int y = (int) feet.yCoord - 1;
        int z = (int) feet.zCoord;

        if (!world.isAirBlock(x, y, z))
        {
            return;
        }
        for (int j = y - 1; j >= y - depth && j > 0; j--)
        {
            if (!world.isAirBlock(x, j, z) && !SpellHelper.isBlockFluid(world.getBlock(x, j, z)))
            {
                SpellHelper.swapWithSpell(this, world, x, y, z, j, 0);
                return;
            }
        }
    }
}
