package WayofTime.alchemicalWizardry.common.demonVillage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.common.demonVillage.tileEntity.TEDemonPortal;

/** Where the open portals of a world stand, also those in chunks which are not loaded now. */
public class DemonPortalRegistry extends WorldSavedData
{
    private static final String NAME = "BloodMagicDemonPortals";

    private final List<Int3> portals = new ArrayList<Int3>();

    public DemonPortalRegistry(String name)
    {
        super(name);
    }

    private static DemonPortalRegistry get(World world)
    {
        DemonPortalRegistry data = (DemonPortalRegistry) world.perWorldStorage.loadData(DemonPortalRegistry.class, NAME);

        if (data == null)
        {
            data = new DemonPortalRegistry(NAME);
            world.perWorldStorage.setData(NAME, data);
        }

        return data;
    }

    public static void add(World world, int x, int y, int z)
    {
        DemonPortalRegistry data = get(world);
        Int3 pos = new Int3(x, y, z);

        if (!data.portals.contains(pos))
        {
            data.portals.add(pos);
            data.markDirty();
        }
    }

    public static void remove(World world, int x, int y, int z)
    {
        DemonPortalRegistry data = get(world);

        if (data.portals.remove(new Int3(x, y, z)))
        {
            data.markDirty();
        }
    }

    /** Is there another open portal nearer than this, height does not count. */
    public static boolean isNear(World world, int x, int z, int distance)
    {
        DemonPortalRegistry data = get(world);

        for (Iterator<Int3> iterator = data.portals.iterator(); iterator.hasNext(); )
        {
            Int3 pos = iterator.next();
            long dx = pos.xCoord - x;
            long dz = pos.zCoord - z;

            if (dx * dx + dz * dz >= (long) distance * distance)
            {
                continue;
            }

            if (world.blockExists(pos.xCoord, pos.yCoord, pos.zCoord) && !(world.getTileEntity(pos.xCoord, pos.yCoord, pos.zCoord) instanceof TEDemonPortal))
            {
                iterator.remove();
                data.markDirty();
                continue;
            }

            return true;
        }

        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag)
    {
        portals.clear();
        NBTTagList list = tag.getTagList("portals", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < list.tagCount(); i++)
        {
            portals.add(Int3.readFromNBT(list.getCompoundTagAt(i)));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag)
    {
        NBTTagList list = new NBTTagList();

        for (Int3 pos : portals)
        {
            list.appendTag(pos.writeToNBT(new NBTTagCompound()));
        }

        tag.setTag("portals", list);
    }
}
