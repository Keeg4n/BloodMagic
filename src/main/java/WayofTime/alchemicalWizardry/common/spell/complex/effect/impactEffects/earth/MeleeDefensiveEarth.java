package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MeleeDefensiveEarth extends MeleeSpellCenteredWorldEffect
{
    public MeleeDefensiveEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(Math.min(3 * power + 2, 10));
    }

    @Override
    public void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ)
    {
        ForgeDirection dir = SpellHelper.getCompassDirectionForLookVector(player.getLookVec());
        int height = SpellLevels.pick(this.potencyUpgrades, 2, 3, 4, 5);
        int width = Math.min(3, this.potencyUpgrades);
        double price = SpellLevels.price(5, this.costUpgrades);
        int ground = posY;

        //The wall stands on the ground, also when the look ends in it
        if (!world.isAirBlock(posX, ground, posZ))
        {
            ground++;
        }
        for (int j = 0; j < height; j++)
        {
            for (int i = -width; i <= width; i++)
            {
                if (world.isAirBlock(posX + i * dir.offsetZ, ground + j, posZ + i * dir.offsetX))
                {
                    SpellHelper.swapWithSpell(this, world, posX + i * dir.offsetZ, ground + j, posZ + i * dir.offsetX, ground + j - height, price);
                }
            }
        }
    }
}
