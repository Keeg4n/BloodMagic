package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class MeleeEnvironmentalEarth extends MeleeSpellCenteredWorldEffect
{
    public MeleeEnvironmentalEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
        this.setRange(Math.min(3 * power + 2, 10));
    }

    @Override
    public void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ)
    {
        boolean full = this.powerUpgrades >= 3 && this.potencyUpgrades >= 3;
        double price = SpellLevels.price(100, this.costUpgrades);

        for (int[] at : SpellArea.bigCube(this.potencyUpgrades))
        {
            int x = posX + at[0];
            int y = posY + at[1];
            int z = posZ + at[2];
            Block block = world.getBlock(x, y, z);

            if (world.isAirBlock(x, y, z) || Item.getItemFromBlock(block) == null)
            {
                continue;
            }

            ItemStack crushed = crush(new ItemStack(block, 1, world.getBlockMetadata(x, y, z)), full);
            if (crushed != null && SpellGuard.mayChange(world, x, y, z, price))
            {
                world.setBlockToAir(x, y, z);
                world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, crushed));
            }
        }
    }

    /**
     * The full spell doubles the ore, a weaker one does not. A native cluster of Thaumcraft smelts into two ingots, without Thaumcraft it is
     * dust. Returns null if there is neither.
     */
    private static ItemStack crush(ItemStack ore, boolean full)
    {
        ItemStack cluster = SpellHelper.getOreProduct(ore, "cluster");
        if (cluster != null)
        {
            return full ? cluster : ore;
        }

        ItemStack dust = SpellHelper.getOreProduct(ore, "dust");
        if (dust != null)
        {
            dust.stackSize = full ? 2 : 1;
        }
        return dust;
    }
}
