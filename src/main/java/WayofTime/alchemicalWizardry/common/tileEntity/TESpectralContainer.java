package WayofTime.alchemicalWizardry.common.tileEntity;

import WayofTime.alchemicalWizardry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

public class TESpectralContainer extends TileEntity
{
    private Block containedBlock;
    private int containedMeta;

    private int ticksRemaining;

    public TESpectralContainer()
    {
        ticksRemaining = 0;
    }

    @Override
    public void readFromNBT(NBTTagCompound par1NBTTagCompound)
    {
        super.readFromNBT(par1NBTTagCompound);

        if (par1NBTTagCompound.hasKey("Block"))
        {
            containedBlock = Block.getBlockFromName(par1NBTTagCompound.getString("Block"));
            containedMeta = par1NBTTagCompound.getInteger("Meta");
        } else
        {
            //Older worlds kept the liquid as an item
            ItemStack item = ItemStack.loadItemStackFromNBT(par1NBTTagCompound.getTagList("Inventory", Constants.NBT.TAG_COMPOUND).getCompoundTagAt(0));
            containedBlock = item == null ? null : Block.getBlockFromItem(item.getItem());
            containedMeta = item == null ? 0 : item.getItemDamage();
        }

        ticksRemaining = par1NBTTagCompound.getInteger("ticksRemaining");
    }

    @Override
    public void writeToNBT(NBTTagCompound par1NBTTagCompound)
    {
        super.writeToNBT(par1NBTTagCompound);

        if (containedBlock != null)
        {
            par1NBTTagCompound.setString("Block", Block.blockRegistry.getNameForObject(containedBlock));
            par1NBTTagCompound.setInteger("Meta", containedMeta);
        }

        par1NBTTagCompound.setInteger("ticksRemaining", ticksRemaining);
    }

    @Override
    public void updateEntity()
    {
        super.updateEntity();

        this.ticksRemaining--;

        if (this.ticksRemaining <= 0)
        {
            this.returnContainedBlock();
        }
    }

    public static boolean createSpectralBlockAtLocation(World world, int x, int y, int z, int duration)
    {
        Block block = world.getBlock(x, y, z);

        if (block == null || block.isAir(world, x, y, z))
        {
            return false;
        }

        if (world.getTileEntity(x, y, z) == null)
        {
            int meta = world.getBlockMetadata(x, y, z);

            world.setBlock(x, y, z, ModBlocks.blockSpectralContainer);
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TESpectralContainer)
            {
                ((TESpectralContainer) tile).setContainedBlock(block, meta);
                ((TESpectralContainer) tile).setDuration(duration);
                return true;
            }
        }

        return false;
    }

    public void setDuration(int dur)
    {
        this.ticksRemaining = dur;
    }

    public void resetDuration(int dur)
    {
        if (this.ticksRemaining < dur)
        {
            this.ticksRemaining = dur;
        }
    }

    public void setContainedBlock(Block block, int meta)
    {
        this.containedBlock = block;
        this.containedMeta = meta;
    }

    public void returnContainedBlock()
    {
        if (containedBlock != null)
        {
            this.worldObj.setBlock(xCoord, yCoord, zCoord, containedBlock, containedMeta, 6);
        } else
        {
            this.worldObj.setBlockToAir(xCoord, yCoord, zCoord);
        }
    }
}
