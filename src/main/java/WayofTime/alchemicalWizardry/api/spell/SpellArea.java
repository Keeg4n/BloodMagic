package WayofTime.alchemicalWizardry.api.spell;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The blocks around the target of a spell, as offsets from it. */
public final class SpellArea
{
    private SpellArea()
    {
    }

    /** All offsets of a box, the nearest to its centre column first: a spell that runs out of blocks leaves a hole and not a slice. */
    public static List<int[]> nearestFirst(int horizontal, int minY, int maxY)
    {
        return nearestFirst(-horizontal, horizontal, minY, maxY, -horizontal, horizontal);
    }

    public static List<int[]> nearestFirst(int minX, int maxX, int minY, int maxY, int minZ, int maxZ)
    {
        List<int[]> offsets = new ArrayList<int[]>();
        for (int i = minX; i <= maxX; i++)
        {
            for (int j = minY; j <= maxY; j++)
            {
                for (int k = minZ; k <= maxZ; k++)
                {
                    offsets.add(new int[]{i, j, k});
                }
            }
        }
        Collections.sort(offsets, new Comparator<int[]>()
        {
            @Override
            public int compare(int[] a, int[] b)
            {
                return Integer.compare(a[0] * a[0] + a[1] * a[1] + a[2] * a[2], b[0] * b[0] + b[1] * b[1] + b[2] * b[2]);
            }
        });
        return offsets;
    }

    /** One block, 3x3x1, 3x3x3 and 5x5x5. */
    public static List<int[]> bigCube(int level)
    {
        return nearestFirst(SpellLevels.pick(level, 0, 1, 1, 2), -SpellLevels.pick(level, 0, 0, 1, 2), SpellLevels.pick(level, 0, 0, 1, 2));
    }

    /** One block, 9, 18 and 27 blocks of a 3x3x3 cube. */
    public static List<int[]> smallCube(int level)
    {
        List<int[]> cube = nearestFirst(1, -1, 1);
        return new ArrayList<int[]>(cube.subList(0, SpellLevels.pick(level, 1, 9, 18, 27)));
    }
}
