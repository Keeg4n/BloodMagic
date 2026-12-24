package WayofTime.alchemicalWizardry.common.items;

import java.util.List;
import java.util.Locale;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import WayofTime.alchemicalWizardry.api.alchemy.energy.Reagent;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentRegistry;

/** What the ritual Symmetry of the Omega adds to the bound pickaxe, axe and shovel. A tool holds one, a new one replaces it. */
public enum BoundToolUpgrade
{
    /** A bigger cube with the best orb. */
    EARTH,
    /** Smelts the drops. */
    FIRE,
    /** The drops go to the inventory. */
    AIR,
    /** Takes water and lava too. */
    WATER;

    private static final String TAG = "BoundUpgrade";

    public static BoundToolUpgrade forReagent(Reagent reagent)
    {
        if (reagent == ReagentRegistry.terraeReagent)
        {
            return EARTH;
        }
        if (reagent == ReagentRegistry.incendiumReagent)
        {
            return FIRE;
        }
        if (reagent == ReagentRegistry.aetherReagent)
        {
            return AIR;
        }
        return reagent == ReagentRegistry.aquasalusReagent ? WATER : null;
    }

    public static boolean isBoundTool(ItemStack stack)
    {
        Item item = stack == null ? null : stack.getItem();
        return item instanceof BoundPickaxe || item instanceof BoundAxe || item instanceof BoundShovel;
    }

    /** The upgrade of this tool or null. */
    public static BoundToolUpgrade of(ItemStack stack)
    {
        String name = stack.hasTagCompound() ? stack.getTagCompound().getString(TAG) : "";
        for (BoundToolUpgrade upgrade : values())
        {
            if (upgrade.name().equals(name))
            {
                return upgrade;
            }
        }
        return null;
    }

    /** Returns false if the tool has this upgrade already. */
    public boolean install(ItemStack stack)
    {
        if (of(stack) == this)
        {
            return false;
        }
        if (!stack.hasTagCompound())
        {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.getTagCompound().setString(TAG, this.name());
        return true;
    }

    public static void addInformation(ItemStack stack, List<String> lines)
    {
        lines.add(StatCollector.translateToLocal("tooltip.boundtool.cube"));
        BoundToolUpgrade upgrade = of(stack);
        if (upgrade != null)
        {
            lines.add(StatCollector.translateToLocal("tooltip.boundtool.upgrade." + upgrade.name().toLowerCase(Locale.ENGLISH)));
        }
    }
}
