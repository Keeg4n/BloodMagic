package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.MeleeSpellCenteredWorldEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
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
        this.setRange(3 * power + 2);
    }

    @Override
    public void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ)
    {
        int radius = this.potencyUpgrades;

        for (int[] at : SpellGuard.nearestFirst(radius, -radius, radius))
        {
            int i = at[0];
            int j = at[1];
            int k = at[2];

            if (!world.isAirBlock(posX + i, posY + j, posZ + k) && world.getTileEntity(posX + i, posY + j, posZ + k) == null)
            {
                Block block = world.getBlock(posX + i, posY + j, posZ + k);
                if (Item.getItemFromBlock(block) == null)
                {
                    continue;
                }

                ItemStack stack = new ItemStack(block, 1, world.getBlockMetadata(posX + i, posY + j, posZ + k));

                ItemStack dustStack = SpellHelper.getDustForOre(stack);

                if (dustStack != null && SpellGuard.mayChange(world, posX + i, posY + j, posZ + k))
                {
                    dustStack.stackSize *= 3;
                    world.spawnEntityInWorld(new EntityItem(world, posX, posY, posZ, dustStack));

                    world.setBlockToAir(posX + i, posY + j, posZ + k);
                }
            }
        }
    }
}
