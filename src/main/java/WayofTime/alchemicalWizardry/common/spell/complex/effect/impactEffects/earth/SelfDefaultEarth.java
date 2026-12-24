package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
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
        int horizRadius = this.powerUpgrades;
        int vertRange = 5 + 10 * this.potencyUpgrades;

        Vec3 blockVec = SpellHelper.getEntityBlockVector(player);

        int posX = (int) (blockVec.xCoord);
        int posY = (int) (blockVec.yCoord) - 1;
        int posZ = (int) (blockVec.zCoord);

        for (int[] at : SpellGuard.nearestFirst(horizRadius, 0, 0))
        {
            int i = at[0];
            int k = at[2];

            if (!world.isAirBlock(posX + i, posY, posZ + k))
            {
                continue;
            }

            for (int j = -1; j >= -vertRange; j--)
            {
                if (!world.isAirBlock(posX + i, posY + j, posZ + k) && !SpellHelper.isBlockFluid(world.getBlock(posX + i, posY + j, posZ + k)))
                {
                    SpellHelper.swapWithSpell(this, world, posX + i, posY, posZ + k, posY + j);

                    break;
                }
            }
        }
    }
}
