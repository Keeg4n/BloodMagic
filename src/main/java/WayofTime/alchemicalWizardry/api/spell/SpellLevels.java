package WayofTime.alchemicalWizardry.api.spell;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import WayofTime.alchemicalWizardry.common.protection.SpellGuard;

/**
 * What the three levels of the upgrades mean in numbers. The third level is the full strength of a spell, without upgrades it is weak.
 */
public final class SpellLevels
{
    private static final Map<String, Integer> COOLDOWNS = new HashMap<String, Integer>();

    static
    {
        COOLDOWNS.put("projectile.fire.defensive", 60);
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

    /** Ticks before the next cast after this effect, 0 - only the common cooldown. */
    public static int cooldownOf(String key)
    {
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

    /** One block, 3x3x1, 3x3x3 and 5x5x5. */
    public static List<int[]> bigCube(int level)
    {
        return SpellGuard.nearestFirst(pick(level, 0, 1, 1, 2), -pick(level, 0, 0, 1, 2), pick(level, 0, 0, 1, 2));
    }

    /** One block, 9, 18 and 27 blocks of a 3x3x3 cube. */
    public static List<int[]> smallCube(int level)
    {
        List<int[]> cube = SpellGuard.nearestFirst(1, -1, 1);
        return new ArrayList<int[]>(cube.subList(0, pick(level, 1, 9, 18, 27)));
    }
}
