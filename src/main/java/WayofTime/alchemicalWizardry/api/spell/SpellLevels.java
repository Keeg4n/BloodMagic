package WayofTime.alchemicalWizardry.api.spell;

import java.util.HashMap;
import java.util.Map;

/**
 * What the three levels of the upgrades mean in numbers. The third level is the full strength of a spell, without upgrades it is weak.
 */
public final class SpellLevels
{
    /** The only spell that gets faster with the upgrades. */
    private static final String SMELTING = "projectile.fire.defensive";
    private static final Map<String, Integer> COOLDOWNS = new HashMap<String, Integer>();

    static
    {
        COOLDOWNS.put("projectile.fire.environmental", 40);
        COOLDOWNS.put("projectile.ice.defensive", 60);
        COOLDOWNS.put("projectile.ice.environmental", 60);
        COOLDOWNS.put("projectile.earth.defensive", 40);
        COOLDOWNS.put("self.fire.environmental", 60);
        COOLDOWNS.put("self.wind.environmental", 60);
        COOLDOWNS.put("self.earth.environmental", 100);
        COOLDOWNS.put("melee.fire.offensive", 300);
        COOLDOWNS.put("melee.fire.defensive", 100);
        COOLDOWNS.put("melee.ice.defensive", 80);
        COOLDOWNS.put("melee.wind.default", 40);
        COOLDOWNS.put("melee.wind.offensive", 60);
        COOLDOWNS.put("melee.wind.environmental", 40);
        COOLDOWNS.put("melee.earth.default", 100);
        COOLDOWNS.put("melee.earth.defensive", 80);
    }

    private SpellLevels()
    {
    }

    /** Ticks before the next cast of this effect, 0 - only the common cooldown. */
    public static int cooldownOf(String key, int powerUpgrades)
    {
        if (SMELTING.equals(key))
        {
            return pick(powerUpgrades, 60, 45, 30, 20);
        }
        Integer ticks = COOLDOWNS.get(key);
        return ticks == null ? 0 : ticks;
    }

    /** The value for the level: without upgrades, with one, two and three. */
    public static int pick(int level, int... values)
    {
        return values[Math.max(0, Math.min(level, values.length - 1))];
    }

    public static double pick(int level, double... values)
    {
        return values[Math.max(0, Math.min(level, values.length - 1))];
    }

    /** LP with the cost upgrades taken into account. */
    public static double price(double lp, int costUpgrades)
    {
        return lp * Math.pow(0.85, costUpgrades);
    }
}
