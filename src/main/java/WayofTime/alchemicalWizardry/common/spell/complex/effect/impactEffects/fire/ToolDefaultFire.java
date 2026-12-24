package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.ItemManipulator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

public class ToolDefaultFire extends ItemManipulator
{
    public ToolDefaultFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public List<ItemStack> handleItemsOnBlockBroken(ItemStack toolStack, List<ItemStack> itemList)
    {
        List<ItemStack> newList = new LinkedList<ItemStack>();
        double price = SpellLevels.price(10, this.costUpgrades);

        for (ItemStack item : itemList)
        {
            ItemStack smelted = item == null ? null : FurnaceRecipes.smelting().getSmeltingResult(item);
            if (smelted != null && SpellGuard.charge(price * item.stackSize))
            {
                smelted = smelted.copy();
                smelted.stackSize *= item.stackSize;
                newList.add(smelted);
            }
            else
            {
                newList.add(item);
            }
        }
        return newList;
    }
}
