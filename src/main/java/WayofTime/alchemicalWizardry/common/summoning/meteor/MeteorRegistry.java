package WayofTime.alchemicalWizardry.common.summoning.meteor;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;

import java.util.ArrayList;
import java.util.List;

public class MeteorRegistry
{
    public static List<MeteorParadigm> paradigmList = new ArrayList();

    public static void registerMeteorParadigm(MeteorParadigm paradigm)
    {
        paradigmList.add(paradigm);
    }

    public static void registerMeteorParadigm(ItemStack stack, String[] oreList, int radius)
    {
        if (stack != null && oreList != null)
        {
            MeteorParadigm meteor = new MeteorParadigm(stack, radius);
            meteor.parseStringArray(oreList);
            paradigmList.add(meteor);
        }
    }

    /**
     * Adds a meteor from one line of the config: focus | radius | LP | block in the middle | block, chance, block, chance...
     * A meteor of a mod that is not installed is left out.
     */
    public static void registerFromConfig(String line)
    {
        String[] parts = line.split("\\|");
        try
        {
            ItemStack focus = MeteorNames.findItem(parts[0].trim());
            if (focus == null)
            {
                return;
            }

            MeteorParadigm meteor = new MeteorParadigm(focus, Integer.parseInt(parts[1].trim()));
            meteor.cost = Math.max(0, Integer.parseInt(parts[2].trim()));
            meteor.coreBlock = parts[3].trim();
            meteor.parseStringArray(parts[4].trim().split("\\s*,\\s*"));
            paradigmList.add(meteor);
        } catch (IndexOutOfBoundsException e)
        {
            AlchemicalWizardry.logger.error("Meteor in the config has too few parts: " + line);
        } catch (NumberFormatException e)
        {
            AlchemicalWizardry.logger.error("Meteor in the config has a wrong number: " + line);
        }
    }

    public static void createMeteorImpact(World world, int x, int y, int z, int paradigmID, boolean[] flags, Entity meteor, EntityPlayer owner)
    {
        if (paradigmID < paradigmList.size())
        {
            paradigmList.get(paradigmID).createMeteorImpact(world, x, y, z, flags, meteor, owner);
        }
    }

    public static int getParadigmIDForItem(ItemStack stack)
    {
        if (stack == null)
        {
            return -1;
        }

        for (int i = 0; i < paradigmList.size(); i++)
        {
            ItemStack focusStack = paradigmList.get(i).focusStack;

            if (focusStack != null && focusStack.getItem() == stack.getItem() && (focusStack.getItemDamage() == OreDictionary.WILDCARD_VALUE || focusStack.getItemDamage() == stack.getItemDamage()))
            {
                return i;
            }
        }

        return -1;
    }

    public static boolean isValidParadigmItem(ItemStack stack)
    {
        return getParadigmIDForItem(stack) != -1;
    }
}
