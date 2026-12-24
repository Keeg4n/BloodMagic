package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class SelfEnvironmentalFire extends SelfSpellEffect
{
    public SelfEnvironmentalFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        int posX = (int) Math.round(player.posX - 0.5f);
        int posY = (int) player.posY;
        int posZ = (int) Math.round(player.posZ - 0.5f);

        int powRadius = this.powerUpgrades;
        int potRadius = this.potencyUpgrades - 1;

        for (int[] at : SpellGuard.nearestFirst(powRadius, -powRadius, powRadius))
        {
            int i = at[0];
            int j = at[1];
            int k = at[2];

            if (world.isAirBlock(posX + i, posY + j, posZ + k) && Blocks.fire.canPlaceBlockAt(world, posX + i, posY + j, posZ + k) && SpellGuard.mayChange(world, posX + i, posY + j, posZ + k))
            {
                world.setBlock(posX + i, posY + j, posZ + k, Blocks.fire);

            }
        }

        for (int[] at : SpellGuard.nearestFirst(potRadius, -potRadius, potRadius))
        {
            int i = at[0];
            int j = at[1];
            int k = at[2];

            if (!world.isAirBlock(posX + i, posY + j, posZ + k))
            {
                SpellHelper.smeltBlockInWorld(world, posX + i, posY + j, posZ + k);
            }
        }

    }
}
