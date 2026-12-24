package WayofTime.alchemicalWizardry.api.spell;

import net.minecraft.block.Block;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * What an admin can limit in the complex spells, filled from the "ComplexSpells" section of the config.
 */
public final class SpellSettings
{
    /** Keys like "projectile.fire.offensive", see {@link #keyOf}. */
    public static final Set<String> disabledEffects = new HashSet<String>();
    public static int cooldownTicks = 20;
    /** 0 - no limit, the same for the other three. */
    public static int maxBlocksPerCast = 729;
    public static int maxUpgrades = 3;
    public static int maxEffects = 0;
    public static int maxProjectileDistance = 8;
    public static boolean payWithHealth = false;

    private static String[] naturalNames = new String[0];
    private static String[] junkNames = new String[0];
    private static Set<String> natural;
    private static Set<String> junk;

    private SpellSettings()
    {
    }

    public static void setDisabledEffects(String[] keys)
    {
        disabledEffects.clear();
        for (String key : keys)
        {
            disabledEffects.add(key.trim().toLowerCase(Locale.ENGLISH));
        }
    }

    public static String keyOf(Class paradigm, ComplexSpellType type, ComplexSpellModifier modifier)
    {
        String name = paradigm.getSimpleName().replace("SpellParadigm", "");
        return (name + "." + SpellEffectRegistry.getKeyForType(type) + "." + SpellEffectRegistry.getKeyForModifier(modifier)).toLowerCase(Locale.ENGLISH);
    }

    public static boolean isDisabled(Class paradigm, SpellEffect effect)
    {
        return !disabledEffects.isEmpty() && disabledEffects.contains(keyOf(paradigm, effect.type, effect.modifier));
    }

    /** How many of the power or potency upgrades count. */
    public static int limitUpgrades(int upgrades)
    {
        return maxUpgrades > 0 ? Math.min(upgrades, maxUpgrades) : upgrades;
    }

    /** Names like "minecraft:stone" (any metadata) or "minecraft:stone:0". Names of mods that are not installed do nothing. */
    public static void setBlockLists(String[] naturalBlocks, String[] junkBlocks)
    {
        naturalNames = naturalBlocks;
        junkNames = junkBlocks;
        natural = null;
        junk = null;
    }

    /** Stone, dirt and the like that the world is made of: the only blocks some of the spells may move or destroy. */
    public static boolean isNatural(Block block, int meta)
    {
        if (natural == null)
        {
            natural = namesOf(naturalNames);
        }
        return isListed(natural, block, meta);
    }

    /** What the junk filter throws away when it has no chest with samples. */
    public static boolean isJunk(Block block, int meta)
    {
        if (junk == null)
        {
            junk = namesOf(junkNames);
        }
        return isListed(junk, block, meta);
    }

    private static Set<String> namesOf(String[] names)
    {
        Set<String> set = new HashSet<String>();
        for (String name : names)
        {
            set.add(name.trim());
        }
        return set;
    }

    private static boolean isListed(Set<String> names, Block block, int meta)
    {
        String name = Block.blockRegistry.getNameForObject(block);
        return name != null && (names.contains(name) || names.contains(name + ":" + meta));
    }
}
