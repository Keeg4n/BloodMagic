package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.spell.SelfSpellEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.block.BlockSpellIce;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class SelfEnvironmentalIce extends SelfSpellEffect
{
    public SelfEnvironmentalIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onSelfUse(World world, EntityPlayer player)
    {
        ForgeDirection look = SpellHelper.getCompassDirectionForLookVector(player.getLookVec());
        int width = Math.min(3, this.potencyUpgrades);
        int length = SpellLevels.pick(this.powerUpgrades, 3, 5, 6, 8);
        Vec3 feet = SpellHelper.getEntityBlockVector(player);

        for (int j = 0; j < length; j++)
        {
            for (int i = -width; i <= width; i++)
            {
                SpellHelper.placeWithSpell(world, (int) feet.xCoord + i * look.offsetZ + j * look.offsetX, (int) feet.yCoord - 1, (int) feet.zCoord + i * look.offsetX + j * look.offsetZ, ModBlocks.blockSpellIce, BlockSpellIce.LONG);
            }
        }
    }
}
