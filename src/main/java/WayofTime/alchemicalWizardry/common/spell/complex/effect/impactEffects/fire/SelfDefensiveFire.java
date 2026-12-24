package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class SelfDefensiveFire extends SelfSpellEffect
{

    public SelfDefensiveFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        int horizRange = this.powerUpgrades;
        int vertDepth = 3 * this.potencyUpgrades + 1;

        Vec3 blockVector = SpellHelper.getEntityBlockVector(player);

        int posX = (int) (blockVector.xCoord);
        int posY = (int) (blockVector.yCoord);
        int posZ = (int) (blockVector.zCoord);

        for (int[] at : SpellGuard.nearestFirst(horizRange, -vertDepth, -1))
        {
            int i = at[0];
            int j = at[1];
            int k = at[2];

            if (world.isAirBlock(posX + i, posY + j, posZ + k) && SpellGuard.mayChange(world, posX + i, posY + j, posZ + k))
            {
                world.setBlock(posX + i, posY + j, posZ + k, Blocks.flowing_lava, 7, 3);
            }
        }
    }
}
