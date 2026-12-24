package WayofTime.alchemicalWizardry.common.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.event.TeleposeEvent;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.demonVillage.tileEntity.TEDemonPortal;
import WayofTime.alchemicalWizardry.common.items.TelepositionFocus;
import WayofTime.alchemicalWizardry.common.tileEntity.TEInventory;
import WayofTime.alchemicalWizardry.common.tileEntity.TETeleposer;
import codechicken.multipart.MultipartHelper;
import codechicken.multipart.TileMultipart;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockTeleposer extends BlockContainer
{
    @SideOnly(Side.CLIENT)
    private IIcon topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon sideIcon2;
    @SideOnly(Side.CLIENT)
    private IIcon bottomIcon;

    public BlockTeleposer()
    {
        super(Material.rock);
        setHardness(2.0F);
        setResistance(5.0F);
        setCreativeTab(AlchemicalWizardry.tabBloodMagic);
        this.setBlockName("bloodTeleposer");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister)
    {
        this.topIcon = iconRegister.registerIcon("AlchemicalWizardry:Teleposer_Top");
        this.sideIcon2 = iconRegister.registerIcon("AlchemicalWizardry:Teleposer_Side");
        this.bottomIcon = iconRegister.registerIcon("AlchemicalWizardry:Teleposer_Side");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta)
    {
        switch (side)
        {
            case 0:
                return bottomIcon;
            case 1:
                return topIcon;
            default:
                return sideIcon2;
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int idk, float what, float these, float are)
    {
        ItemStack playerItem = player.getCurrentEquippedItem();

        if (playerItem != null)
        {
            if (playerItem.getItem() instanceof TelepositionFocus)
            {
            	SoulNetworkHandler.checkAndSetItemPlayer(playerItem, player);
            	
                if (playerItem.getTagCompound() == null)
                {
                    playerItem.setTagCompound(new NBTTagCompound());
                }

                NBTTagCompound itemTag = playerItem.getTagCompound();
                itemTag.setInteger("xCoord", x);
                itemTag.setInteger("yCoord", y);
                itemTag.setInteger("zCoord", z);
                itemTag.setInteger("dimensionId", world.provider.dimensionId);
                return true;
            }
        }
        player.openGui(AlchemicalWizardry.instance, 1, world, x, y, z);
        return true;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
    {
        TileEntity tile = world.getTileEntity(x, y, z);

        if (tile instanceof TETeleposer && placer instanceof EntityPlayer)
        {
            ((TETeleposer) tile).setOwner(placer.getCommandSenderName());
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block par5, int par6)
    {
        dropItems(world, x, y, z);
        super.breakBlock(world, x, y, z, par5, par6);
    }

    private void dropItems(World world, int x, int y, int z)
    {
        Random rand = new Random();
        TileEntity tileEntity = world.getTileEntity(x, y, z);

        if (!(tileEntity instanceof IInventory))
        {
            return;
        }

        IInventory inventory = (IInventory) tileEntity;

        for (int i = 0; i < inventory.getSizeInventory(); i++)
        {
            ItemStack item = inventory.getStackInSlot(i);

            if (item != null && item.stackSize > 0)
            {
                float rx = rand.nextFloat() * 0.8F + 0.1F;
                float ry = rand.nextFloat() * 0.8F + 0.1F;
                float rz = rand.nextFloat() * 0.8F + 0.1F;
                EntityItem entityItem = new EntityItem(world, x + rx, y + ry, z + rz, new ItemStack(item.getItem(), item.stackSize, item.getItemDamage()));

                if (item.hasTagCompound())
                {
                    entityItem.getEntityItem().setTagCompound((NBTTagCompound) item.getTagCompound().copy());
                }

                float factor = 0.05F;
                entityItem.motionX = rand.nextGaussian() * factor;
                entityItem.motionY = rand.nextGaussian() * factor + 0.2F;
                entityItem.motionZ = rand.nextGaussian() * factor;
                world.spawnEntityInWorld(entityItem);
                item.stackSize = 0;
            }
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta)
    {
        return new TETeleposer();
    }
    
    public static boolean swapBlocks(Object caller, World worldI, World worldF, int xi, int yi, int zi, int xf, int yf, int zf)
    {
    	return swapBlocks(caller, worldI, worldF, xi, yi, zi, xf, yf, zf, true, 3);
    }
    
    public static boolean swapBlocksWithoutSound(Object caller, World worldI, World worldF, int xi, int yi, int zi, int xf, int yf, int zf)
    {
    	return swapBlocks(caller, worldI, worldF, xi, yi, zi, xf, yf, zf, false, 3);
    }

    /** Something to move, and both blocks may be moved at all. Unbreakable blocks and portals stay, a demon portal is moved only by itself. */
    public static boolean canSwap(Object caller, World worldI, World worldF, int xi, int yi, int zi, int xf, int yf, int zf)
    {
        Block blockI = worldI.getBlock(xi, yi, zi);
        Block blockF = worldF.getBlock(xf, yf, zf);

        if (blockI == Blocks.air && blockF == Blocks.air)
        {
            return false;
        }

        if (!(caller instanceof TEDemonPortal) && (blockI == ModBlocks.blockDemonPortal || blockF == ModBlocks.blockDemonPortal))
        {
            return false;
        }

        return blockI.getBlockHardness(worldI, xi, yi, zi) >= 0 && blockF.getBlockHardness(worldF, xf, yf, zf) >= 0;
    }

    public static boolean swapBlocks(Object caller, World worldI, World worldF, int xi, int yi, int zi, int xf, int yf, int zf, boolean doSound, int flag)
    {
        if (!canSwap(caller, worldI, worldF, xi, yi, zi, xf, yf, zf))
        {
            return false;
        }

        Block blockI = worldI.getBlock(xi, yi, zi);
        Block blockF = worldF.getBlock(xf, yf, zf);
        int metaI = worldI.getBlockMetadata(xi, yi, zi);
        int metaF = worldF.getBlockMetadata(xf, yf, zf);
        
        TeleposeEvent evt = new TeleposeEvent(worldI, xi, yi, zi, blockI, metaI, worldF, xf, yf, zf, blockF, metaF);
        if (MinecraftForge.EVENT_BUS.post(evt))
            return false;

        TileEntity tileEntityI = worldI.getTileEntity(xi, yi, zi);
        TileEntity tileEntityF = worldF.getTileEntity(xf, yf, zf);

        //An open window keeps the old tile entity, its items could be taken out of both
        closeWindows(worldI, tileEntityI);
        closeWindows(worldF, tileEntityF);

        //Both copies have to be ready before anything is changed
        TileEntity newTileEntityI = copyTile(tileEntityI, worldF);
        TileEntity newTileEntityF = copyTile(tileEntityF, worldI);

        if (tileEntityI != null && newTileEntityI == null || tileEntityF != null && newTileEntityF == null)
        {
            return false;
        }

        emptyInventory(tileEntityI);
        emptyInventory(tileEntityF);
        
        if(doSound)
        {
        	worldI.playSoundEffect(xi, yi, zi, "mob.endermen.portal", 1.0F, 1.0F);
            worldF.playSoundEffect(xf, yf, zf, "mob.endermen.portal", 1.0F, 1.0F);
        }
        
        //CLEAR TILES
        worldF.setTileEntity(xf, yf, zf, blockF.createTileEntity(worldF, metaF));
        worldI.setTileEntity(xi, yi, zi, blockI.createTileEntity(worldI, metaI));

        //TILES CLEARED
        worldF.setBlock(xf, yf, zf, blockI, metaI, flag);
        placeTile(worldF, xf, yf, zf, newTileEntityI);

        worldI.setBlock(xi, yi, zi, blockF, metaF, flag);
        placeTile(worldI, xi, yi, zi, newTileEntityF);

        return true;
    }

    private static TileEntity copyTile(TileEntity tile, World target)
    {
        if (tile == null)
        {
            return null;
        }

        NBTTagCompound tag = new NBTTagCompound();
        tile.writeToNBT(tag);

        return AlchemicalWizardry.isFMPLoaded && isMultipart(tile) ? createMultipartFromNBT(target, tag) : TileEntity.createAndLoadEntity(tag);
    }

    private static void placeTile(World world, int x, int y, int z, TileEntity tile)
    {
        if (tile == null)
        {
            return;
        }

        world.setTileEntity(x, y, z, tile);

        tile.xCoord = x;
        tile.yCoord = y;
        tile.zCoord = z;

        if (AlchemicalWizardry.isFMPLoaded && isMultipart(tile))
        {
            sendDescriptorOfTile(world, tile);
        }
    }

    private static void closeWindows(World world, TileEntity tile)
    {
        if (!(tile instanceof IInventory) || world.isRemote)
        {
            return;
        }

        for (Object object : new ArrayList<Object>(world.playerEntities))
        {
            EntityPlayer player = (EntityPlayer) object;
            Container container = player.openContainer;

            if (container == null || container == player.inventoryContainer)
            {
                continue;
            }

            for (Slot slot : (List<Slot>) container.inventorySlots)
            {
                if (slot.inventory == tile || slot.inventory instanceof InventoryLargeChest && ((InventoryLargeChest) slot.inventory).isPartOfLargeChest((IInventory) tile))
                {
                    player.closeScreen();
                    break;
                }
            }
        }
    }

    /** Only where the items are known to be stored in the tile entity itself: elsewhere the slots may be a view of a shared storage. */
    private static void emptyInventory(TileEntity tile)
    {
        if (tile instanceof TEInventory || tile instanceof IInventory && tile.getClass().getName().startsWith("net.minecraft.tileentity."))
        {
            IInventory inventory = (IInventory) tile;

            for (int i = 0; i < inventory.getSizeInventory(); i++)
            {
                inventory.setInventorySlotContents(i, null);
            }
        }
    }
    
    @Optional.Method(modid = "ForgeMultipart")
    public static boolean isMultipart(TileEntity tile)
    {
    	return tile instanceof TileMultipart;
    }
    
    @Optional.Method(modid = "ForgeMultipart")
    public static TileEntity createMultipartFromNBT(World world, NBTTagCompound tag)
    {
    	return MultipartHelper.createTileFromNBT(world, tag);
    }
    
    @Optional.Method(modid = "ForgeMultipart")
    public static void sendDescriptorOfTile(World world, TileEntity tile)
    {
    	MultipartHelper.sendDescPacket(world, tile);
    }
}
