package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.spell.MeleeSpellWorldEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.block.BlockSpellIce;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MeleeDefensiveIce extends MeleeSpellWorldEffect
{
    public MeleeDefensiveIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onWorldEffect(World world, EntityPlayer player)
    {
        ForgeDirection look = SpellHelper.getCompassDirectionForLookVector(player.getLookVec());
        int width = Math.min(3, this.powerUpgrades);
        int height = SpellLevels.pick(this.powerUpgrades, 2, 3, 4, 5);
        int range = this.potencyUpgrades + 1;
        Vec3 feet = SpellHelper.getEntityBlockVector(player);

        for (int i = -width; i <= width; i++)
        {
            for (int j = 0; j < height; j++)
            {
                SpellHelper.placeWithSpell(world, (int) feet.xCoord + range * look.offsetX + i * look.offsetZ, (int) feet.yCoord + j, (int) feet.zCoord + range * look.offsetZ + i * look.offsetX, ModBlocks.blockSpellIce, BlockSpellIce.SHORT);
            }
        }
    }
}
