package WayofTime.alchemicalWizardry.common.items.sigil;

import java.util.List;

import WayofTime.alchemicalWizardry.api.items.interfaces.ISigil;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockStem;
import net.minecraft.block.IGrowable;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.IPlantable;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.harvest.HarvestRegistry;
import WayofTime.alchemicalWizardry.api.items.interfaces.ArmourUpgrade;
import WayofTime.alchemicalWizardry.api.items.interfaces.IHolding;
import WayofTime.alchemicalWizardry.common.items.EnergyItems;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.api.harvest.IHarvestHandler;
import WayofTime.alchemicalWizardry.common.harvest.GenericItemStackHarvestHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class SigilHarvest extends EnergyItems implements IHolding, ArmourUpgrade, ISigil
{
    @SideOnly(Side.CLIENT)
    private IIcon activeIcon;
    @SideOnly(Side.CLIENT)
    private IIcon passiveIcon;

    public SigilHarvest()
    {
        super();
        this.maxStackSize = 1;
        setEnergyUsed(AlchemicalWizardry.sigilHarvestCost);
        setCreativeTab(AlchemicalWizardry.tabBloodMagic);
    }

    @Override
    public void addInformation(ItemStack par1ItemStack, EntityPlayer par2EntityPlayer, List par3List, boolean par4)
    {
        par3List.add(StatCollector.translateToLocal("tooltip.harvestsigil.desc"));

        if (!(par1ItemStack.getTagCompound() == null))
        {
            if (par1ItemStack.getTagCompound().getBoolean("isActive"))
            {
                par3List.add(StatCollector.translateToLocal("tooltip.sigil.state.activated"));
            } else
            {
                par3List.add(StatCollector.translateToLocal("tooltip.sigil.state.deactivated"));
            }

            par3List.add(StatCollector.translateToLocal("tooltip.owner.currentowner") + " " + par1ItemStack.getTagCompound().getString("ownerName"));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister)
    {
        this.itemIcon = iconRegister.registerIcon("AlchemicalWizardry:HarvestGoddessSigil_deactivated");
        this.activeIcon = iconRegister.registerIcon("AlchemicalWizardry:HarvestGoddessSigil_activated");
        this.passiveIcon = iconRegister.registerIcon("AlchemicalWizardry:HarvestGoddessSigil_deactivated");
    }

    @Override
    public IIcon getIcon(ItemStack stack, int renderPass, EntityPlayer player, ItemStack usingItem, int useRemaining)
    {
        if (stack.getTagCompound() == null)
        {
            stack.setTagCompound(new NBTTagCompound());
        }

        NBTTagCompound tag = stack.getTagCompound();

        if (tag.getBoolean("isActive"))
        {
            return this.activeIcon;
        } else
        {
            return this.passiveIcon;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int par1)
    {
        if (par1 == 1)
        {
            return this.activeIcon;
        } else
        {
            return this.passiveIcon;
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer)
    {
        if (!EnergyItems.checkAndSetItemOwner(par1ItemStack, par3EntityPlayer) || par3EntityPlayer.isSneaking())
        {
            return par1ItemStack;
        }

        if (par1ItemStack.getTagCompound() == null)
        {
            par1ItemStack.setTagCompound(new NBTTagCompound());
        }

        NBTTagCompound tag = par1ItemStack.getTagCompound();
        tag.setBoolean("isActive", !(tag.getBoolean("isActive")));

        if (tag.getBoolean("isActive"))
        {
            par1ItemStack.setItemDamage(1);
            tag.setInteger("worldTimeDelay", (int) ((par2World.getTotalWorldTime() - 1) % 200));

            if (!par3EntityPlayer.capabilities.isCreativeMode)
            {
                if (!EnergyItems.syphonBatteries(par1ItemStack, par3EntityPlayer, getEnergyUsed()))
                {
                	tag.setBoolean("isActive", false);
                    par1ItemStack.setItemDamage(par1ItemStack.getMaxDamage());
                }
            }
        } else
        {
            tag.setBoolean("isActive", false);
            par1ItemStack.setItemDamage(par1ItemStack.getMaxDamage());
        }

        return par1ItemStack;
    }

    @Override
    public void onUpdate(ItemStack par1ItemStack, World par2World, Entity par3Entity, int par4, boolean par5)
    {
        if ((!(par3Entity instanceof EntityPlayer)) || par2World.isRemote)
        {
            return;
        }
        
        EntityPlayer par3EntityPlayer = (EntityPlayer) par3Entity;

        if (par1ItemStack.getTagCompound() == null)
        {
            par1ItemStack.setTagCompound(new NBTTagCompound());
        }

        if (EnergyItems.payUpkeep(par1ItemStack, par3EntityPlayer, getEnergyUsed(), 200))
        {
            harvestAround(par2World, par3EntityPlayer);
        }
    }

    /** Ripe plants only, and only where the player may take them: the harvest itself asks nobody. */
    private void harvestAround(World world, EntityPlayer player)
    {
        if (world.getTotalWorldTime() % 20 != 0)
        {
            return;
        }

        int range = 3;
        int verticalRange = 1;
        int posX = (int) Math.round(player.posX - 0.5f);
        int posY = (int) player.posY;
        int posZ = (int) Math.round(player.posZ - 0.5f);

        for (int ix = posX - range; ix <= posX + range; ix++)
        {
            for (int iz = posZ - range; iz <= posZ + range; iz++)
            {
                for (int iy = posY - verticalRange; iy <= posY + verticalRange; iy++)
                {
                    if (mayBeRipe(world, ix, iy, iz) && ClaimGuard.canTouch(player, world, ix, iy, iz))
                    {
                        HarvestRegistry.harvestBlock(world, ix, iy, iz);
                    }
                }
            }
        }
    }

    /** Leaves out what no handler takes, so that the region plugins are not asked about every sprout. */
    private static boolean mayBeRipe(World world, int x, int y, int z)
    {
        Block block = world.getBlock(x, y, z);

        if (block == Blocks.air)
        {
            return false;
        }

        //Added by a script, can be any block
        for (IHarvestHandler handler : HarvestRegistry.handlerList)
        {
            if (handler instanceof GenericItemStackHarvestHandler && ((GenericItemStackHarvestHandler) handler).harvestBlock == block)
            {
                return ((GenericItemStackHarvestHandler) handler).harvestMeta == world.getBlockMetadata(x, y, z);
            }
        }

        if (block == Blocks.reeds || block == Blocks.cactus)
        {
            return world.getBlock(x, y - 1, z) == block && world.getBlock(x, y - 2, z) == block;
        }

        if (block == Blocks.nether_wart)
        {
            return world.getBlockMetadata(x, y, z) >= 3;
        }

        if (block instanceof IGrowable)
        {
            //A plant that takes no more bonemeal has grown up
            return !(block instanceof BlockDoublePlant || block instanceof BlockStem) && !((IGrowable) block).func_149851_a(world, x, y, z, false);
        }

        return block == Blocks.melon_block || block == Blocks.pumpkin || block instanceof IPlantable && !(block instanceof BlockFlower);
    }

	@Override
	public void onArmourUpdate(World world, EntityPlayer player, ItemStack thisItemStack) 
	{
		if(world.isRemote)
		{
			return;
		}
		harvestAround(world, player);
	}

	@Override
	public boolean isUpgrade() {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public int getEnergyForTenSeconds() 
	{
		// TODO Auto-generated method stub
		return 500;
	}
}