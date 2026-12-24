package WayofTime.alchemicalWizardry.common.demonVillage;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.common.demonVillage.tileEntity.TEDemonPortal;

/**
 * One building under construction: the field is cleared, then the blocks are placed, a limited number per tick. The progress is a plain
 * index into both lists, so it is kept in the portal's NBT and goes on after a restart.
 */
public class BuildingSite
{
    public final DemonBuilding building;
    public final int x;
    public final int y;
    public final int z;
    public final ForgeDirection dir;
    /** The road cell of the door and the side of the house, null for the portal building. */
    public DemonVillagePath doorPath;

    private int progress;

    private final List<Int3> columns;
    private final int minY;
    private final int height;
    private int placed;

    public BuildingSite(DemonBuilding building, int x, int y, int z, ForgeDirection dir)
    {
        this.building = building;
        this.x = x;
        this.y = y;
        this.z = z;
        this.dir = dir;
        this.columns = building.schematic.getGriddedPositions(dir);
        this.minY = building.schematic.getMinY();
        this.height = building.schematic.getMaxY() - minY + 1;

        for (BlockSet set : building.schematic.blockList)
        {
            placed += set.getPositions().size();
        }
    }

    /** The chunks of the building with the neighbours which are told about the changed blocks. */
    public boolean isLoaded(World world)
    {
        int minX = x, maxX = x, minZ = z, maxZ = z;

        for (Int3 pos : columns)
        {
            minX = Math.min(minX, x + pos.xCoord);
            maxX = Math.max(maxX, x + pos.xCoord);
            minZ = Math.min(minZ, z + pos.zCoord);
            maxZ = Math.max(maxZ, z + pos.zCoord);
        }

        return world.checkChunksExist(minX - 1, 0, minZ - 1, maxX + 1, 0, maxZ + 1);
    }

    /** The first block of the whole building that must not be changed, null if there is none. */
    public Int3 findRefusal(TEDemonPortal portal, World world)
    {
        for (BlockSet set : building.schematic.blockList)
        {
            for (Int3 position : set.getPositions())
            {
                Int3 offset = BlockSet.rotate(position, dir);
                Int3 pos = new Int3(x + offset.xCoord, y + offset.yCoord, z + offset.zCoord);

                if (set.getBlock() != null && this.isRefused(portal, world, pos))
                {
                    return pos;
                }
            }
        }

        for (int i = 0; i < columns.size() * height; i++)
        {
            Int3 pos = this.getFieldPosition(i);

            if (!world.isAirBlock(pos.xCoord, pos.yCoord, pos.zCoord) && this.isRefused(portal, world, pos))
            {
                return pos;
            }
        }

        return null;
    }

    private boolean isRefused(TEDemonPortal portal, World world, Int3 pos)
    {
        // the portal itself moves out of the way before the building starts
        return world.getBlock(pos.xCoord, pos.yCoord, pos.zCoord) != ModBlocks.blockDemonPortal && !portal.canChange(pos.xCoord, pos.yCoord, pos.zCoord);
    }

    private Int3 getFieldPosition(int index)
    {
        Int3 column = columns.get(index % columns.size());

        return new Int3(x + column.xCoord, y + minY + index / columns.size(), z + column.zCoord);
    }

    /**
     * @return true when the building is finished
     */
    public boolean build(TEDemonPortal portal, World world, int blocks)
    {
        int field = columns.size() * height;

        while (blocks > 0 && progress < field)
        {
            Int3 pos = this.getFieldPosition(progress++);
            Block block = world.getBlock(pos.xCoord, pos.yCoord, pos.zCoord);

            if (block != Blocks.air && block != ModBlocks.blockDemonPortal)
            {
                portal.setVillageBlock(pos.xCoord, pos.yCoord, pos.zCoord, Blocks.air, 0);
                blocks--;
            }
        }

        while (blocks > 0 && progress >= field && progress < field + placed)
        {
            int index = progress++ - field;

            for (BlockSet set : building.schematic.blockList)
            {
                if (index < set.getPositions().size())
                {
                    set.buildAtIndex(portal, world, x, y, z, dir, index, true, building.buildingTier);
                    break;
                }

                index -= set.getPositions().size();
            }

            blocks--;
        }

        return progress >= field + placed;
    }

    public NBTTagCompound writeToNBT(NBTTagCompound tag)
    {
        tag.setString("file", building.fileName);
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        tag.setInteger("dir", dir.ordinal());
        tag.setInteger("progress", progress);

        if (doorPath != null)
        {
            tag.setInteger("doorX", doorPath.xPos);
            tag.setInteger("doorY", doorPath.yPos);
            tag.setInteger("doorZ", doorPath.zPos);
            tag.setInteger("doorDir", doorPath.dir.ordinal());
            tag.setInteger("doorLength", doorPath.length);
        }

        return tag;
    }

    /** Null if the schematic of the building is gone. */
    public static BuildingSite readFromNBT(NBTTagCompound tag)
    {
        for (DemonBuilding build : TEDemonPortal.buildingList)
        {
            if (build.fileName.equals(tag.getString("file")))
            {
                BuildingSite site = new BuildingSite(build, tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"), ForgeDirection.getOrientation(tag.getInteger("dir")));
                site.progress = tag.getInteger("progress");

                if (tag.hasKey("doorLength"))
                {
                    site.doorPath = new DemonVillagePath(tag.getInteger("doorX"), tag.getInteger("doorY"), tag.getInteger("doorZ"), ForgeDirection.getOrientation(tag.getInteger("doorDir")), tag.getInteger("doorLength"));
                }

                return site;
            }
        }

        return null;
    }
}
