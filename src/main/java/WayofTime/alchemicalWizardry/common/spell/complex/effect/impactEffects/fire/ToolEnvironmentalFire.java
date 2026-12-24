package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.OnBreakBlockEffect;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ToolEnvironmentalFire extends OnBreakBlockEffect
{
    public ToolEnvironmentalFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public int onBlockBroken(ItemStack container, World world, EntityPlayer player, Block block, int meta, int x, int y, int z, ForgeDirection sideBroken)
    {
        int cost = (int) (250 * (1 - 0.1f * powerUpgrades) * Math.pow(0.85, costUpgrades));
        int radius = this.powerUpgrades;
        float chance = 0.35f + 0.15f * this.potencyUpgrades;

        for (int[] at : SpellArea.nearestFirst(radius, -radius, radius))
        {
            int i = at[0];
            int j = at[1];
            int k = at[2];

            Block blockAffected = world.getBlock(x + i - sideBroken.offsetX, y + j, z + k - sideBroken.offsetZ);

            if (world.rand.nextFloat() <= chance && (blockAffected == Blocks.gravel || blockAffected == Blocks.stone || blockAffected == Blocks.cobblestone) && SpellGuard.mayChange(world, x + i - sideBroken.offsetX, y + j, z + k - sideBroken.offsetZ))
            {
                if (!SpellGuard.pay(container, player, cost))
                {
                    return 0;
                }
                world.setBlock(x + i - sideBroken.offsetX, y + j, z + k - sideBroken.offsetZ, Blocks.lava);
            }
        }

        return 0;
    }
}
