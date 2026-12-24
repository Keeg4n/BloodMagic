package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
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
        double price = SpellLevels.price(125, this.costUpgrades);

        for (int[] at : SpellArea.smallCube(Math.max(this.powerUpgrades, this.potencyUpgrades)))
        {
            if (!world.isAirBlock(posX + at[0], posY + at[1], posZ + at[2]))
            {
                SpellHelper.smeltBlockInWorld(world, posX + at[0], posY + at[1], posZ + at[2], price);
            }
        }
    }
}
