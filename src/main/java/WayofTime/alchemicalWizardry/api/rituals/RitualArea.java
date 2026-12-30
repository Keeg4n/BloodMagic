package WayofTime.alchemicalWizardry.api.rituals;

/** The box of blocks a ritual reaches, both corners included. */
public final class RitualArea
{
    public final int minX;
    public final int minY;
    public final int minZ;
    public final int maxX;
    public final int maxY;
    public final int maxZ;

    public RitualArea(int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
    {
        this.minX = minX;
        this.minY = Math.max(0, minY);
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = Math.min(255, maxY);
        this.maxZ = maxZ;
    }

    /** As far to every side of the stone as given, up and down as well. */
    public static RitualArea around(IMasterRitualStone stone, int horizontal, int vertical)
    {
        return layers(stone, horizontal, -vertical, vertical);
    }

    /** As far to the sides as given, from the lowest to the highest layer counted from the stone. */
    public static RitualArea layers(IMasterRitualStone stone, int horizontal, int lowest, int highest)
    {
        int x = stone.getXCoord();
        int y = stone.getYCoord();
        int z = stone.getZCoord();
        return new RitualArea(x - horizontal, y + lowest, z - horizontal, x + horizontal, y + highest, z + horizontal);
    }

    public int sizeX()
    {
        return this.maxX - this.minX + 1;
    }

    public int sizeY()
    {
        return this.maxY - this.minY + 1;
    }

    public int sizeZ()
    {
        return this.maxZ - this.minZ + 1;
    }
}
