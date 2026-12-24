package WayofTime.alchemicalWizardry.api.spell;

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
    public static int maxBlocksPerCast = 125;
    public static int maxUpgrades = 4;
    public static int maxEffects = 0;
    public static int maxProjectileDistance = 64;
    public static boolean payWithHealth = false;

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
}
