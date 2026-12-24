package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.spell.MeleeSpellWorldEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MeleeDefensiveFire extends MeleeSpellWorldEffect
{
    public MeleeDefensiveFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onWorldEffect(World world, EntityPlayer player)
    {
        ForgeDirection look = SpellHelper.getCompassDirectionForLookVector(player.getLookVec());
        int width = SpellLevels.pick(this.potencyUpgrades, 0, 1, 1, 2);
        int length = SpellLevels.pick(this.powerUpgrades, 3, 5, 6, 8);
        Vec3 feet = SpellHelper.getEntityBlockVector(player);

        for (int j = 1; j <= length; j++)
        {
            for (int i = -width; i <= width; i++)
            {
                int x = (int) feet.xCoord + i * look.offsetZ + j * look.offsetX;
                int z = (int) feet.zCoord + i * look.offsetX + j * look.offsetZ;

                for (int y = (int) feet.yCoord - 1; y <= (int) feet.yCoord + 1; y++)
                {
                    if (world.isAirBlock(x, y, z) && ModBlocks.blockSpellFire.canPlaceBlockAt(world, x, y, z) && SpellGuard.mayChange(world, x, y, z))
                    {
                        world.setBlock(x, y, z, ModBlocks.blockSpellFire);
                    }
                }
            }
        }
    }
}
