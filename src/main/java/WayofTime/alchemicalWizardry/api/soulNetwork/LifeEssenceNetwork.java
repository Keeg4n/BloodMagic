package WayofTime.alchemicalWizardry.api.soulNetwork;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;


public class LifeEssenceNetwork extends net.minecraft.world.WorldSavedData
{
    private static final String PREFIX = "EssenceNetwork.";

    public int currentEssence;
    public int maxOrb;

    /**
     * The network of a player, never null. Without an owner (an item nobody is bound to) or without a server it is an empty network that is
     * not saved: nothing can be taken from it and nothing stays in it.
     */
    public static LifeEssenceNetwork load(String owner)
    {
        MinecraftServer server = MinecraftServer.getServer();
        World world = server == null || server.worldServers.length == 0 ? null : server.worldServers[0];
        if (world == null || owner == null || owner.isEmpty())
        {
            return new LifeEssenceNetwork("");
        }

        LifeEssenceNetwork data = (LifeEssenceNetwork) world.loadItemData(LifeEssenceNetwork.class, PREFIX + owner);
        if (data == null)
        {
            data = new LifeEssenceNetwork(PREFIX + owner);
            data.readOldFile(world, owner);
            world.setItemData(PREFIX + owner, data);
        }
        return data;
    }

    /** Networks used to be saved under the bare player name, which could be the name of another file in the data folder. */
    private void readOldFile(World world, String owner)
    {
        File file = world.getSaveHandler().getMapFileFromName(owner);
        if (file == null || !file.isFile()) return;
        try
        {
            FileInputStream in = new FileInputStream(file);
            try
            {
                NBTTagCompound tag = CompressedStreamTools.readCompressed(in).getCompoundTag("data");
                if (tag.hasKey("currentEssence"))
                {
                    readFromNBT(tag);
                    markDirty();
                }
            } finally
            {
                in.close();
            }
        } catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public LifeEssenceNetwork(String par1Str)
    {
        super(par1Str);
        currentEssence = 0;
        maxOrb = 0;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbttagcompound)
    {
        currentEssence = nbttagcompound.getInteger("currentEssence");
        maxOrb = nbttagcompound.getInteger("maxOrb");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbttagcompound)
    {
        nbttagcompound.setInteger("currentEssence", currentEssence);
        nbttagcompound.setInteger("maxOrb", maxOrb);
    }
}
