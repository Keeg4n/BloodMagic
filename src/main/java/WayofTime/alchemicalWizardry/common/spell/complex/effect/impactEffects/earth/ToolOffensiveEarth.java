package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SpellParadigm;
import WayofTime.alchemicalWizardry.api.spell.SpellSettings;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.ItemManipulator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ToolOffensiveEarth extends ItemManipulator
{
    public ToolOffensiveEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public List<ItemStack> handleItemsOnBlockBroken(ItemStack toolStack, List<ItemStack> itemList)
    {
        List<ItemStack> newList = new LinkedList<ItemStack>();
        List<ItemStack> filter = toolStack.hasTagCompound() ? SpellParadigm.readFilter(toolStack.getTagCompound(), "JunkFilter") : null;

        for (ItemStack stack : itemList)
        {
            if (stack != null && !(filter == null ? this.isJunk(stack) : SpellParadigm.isFiltered(filter, stack)))
            {
                newList.add(stack);
            }
        }
        return newList;
    }

    private boolean isJunk(ItemStack stack)
    {
        return stack.getItem() instanceof ItemBlock && SpellSettings.isJunk(((ItemBlock) stack.getItem()).field_150939_a, stack.getItemDamage());
    }
}
