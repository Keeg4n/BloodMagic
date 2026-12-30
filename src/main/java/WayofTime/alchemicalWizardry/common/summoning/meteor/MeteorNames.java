package WayofTime.alchemicalWizardry.common.summoning.meteor;

import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import cpw.mods.fml.common.registry.GameData;

/** The names in the meteor config: from the ore dictionary, mod:name or mod:name:metadata. */
final class MeteorNames
{
    private MeteorNames()
    {
    }

    /** Null if nothing has this name. */
    static ItemStack findItem(String name)
    {
        String[] parts = name.split(":");
        if (parts.length < 2)
        {
            return null;
        }

        Item item = GameData.getItemRegistry().getObject(parts[0] + ":" + parts[1]);
        return item == null ? null : new ItemStack(item, 1, parts.length > 2 ? Integer.parseInt(parts[2]) : 0);
    }

    static ItemStack findBlock(String name)
    {
        if (name.contains(":"))
        {
            ItemStack stack = findItem(name);
            return stack != null && stack.getItem() instanceof ItemBlock ? stack : null;
        }

        for (ItemStack stack : OreDictionary.getOres(name))
        {
            if (stack != null && stack.getItem() instanceof ItemBlock)
            {
                return stack;
            }
        }
        return null;
    }
}
