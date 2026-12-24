package WayofTime.alchemicalWizardry.common.items.sigil;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.items.interfaces.ArmourUpgrade;
import WayofTime.alchemicalWizardry.api.items.interfaces.ISigil;
import WayofTime.alchemicalWizardry.common.items.EnergyItems;
import WayofTime.alchemicalWizardry.common.tileEntity.TESpectralBlock;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;

import java.util.List;

public class SigilOfTheBridge extends EnergyItems implements ArmourUpgrade, ISigil
{
    @SideOnly(Side.CLIENT)
    private IIcon activeIcon;
    @SideOnly(Side.CLIENT)
    private IIcon passiveIcon;
    private int tickDelay = 200;

    public SigilOfTheBridge()
    {
        super();
        this.maxStackSize = 1;
        setEnergyUsed(AlchemicalWizardry.sigilBridgeCost);
        setCreativeTab(AlchemicalWizardry.tabBloodMagic);
    }

    @Override
    public void addInformation(ItemStack par1ItemStack, EntityPlayer par2EntityPlayer, List par3List, boolean par4)
    {
        par3List.add(StatCollector.translateToLocal("tooltip.sigilofthebridge.desc1"));
        par3List.add(StatCollector.translateToLocal("tooltip.sigilofthebridge.desc2"));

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
        this.itemIcon = iconRegister.registerIcon("AlchemicalWizardry:BridgeSigil_deactivated");
        this.activeIcon = iconRegister.registerIcon("AlchemicalWizardry:BridgeSigil_activated");
        this.passiveIcon = iconRegister.registerIcon("AlchemicalWizardry:BridgeSigil_deactivated");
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

        if (tag.getBoolean("isActive") && EnergyItems.syphonBatteries(par1ItemStack, par3EntityPlayer, getEnergyUsed()))
        {
            par1ItemStack.setItemDamage(1);
            tag.setInteger("worldTimeDelay", (int) ((par2World.getTotalWorldTime() - 1) % tickDelay));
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
        if (!(par3Entity instanceof EntityPlayer))
        {
            return;
        }

        EntityPlayer par3EntityPlayer = (EntityPlayer) par3Entity;

        if (par1ItemStack.getTagCompound() == null)
        {
            par1ItemStack.setTagCompound(new NBTTagCompound());
        }

        if (EnergyItems.payUpkeep(par1ItemStack, par3EntityPlayer, this.getLPUsed(par1ItemStack), tickDelay))
        {
            if (par2World.getTotalWorldTime() % tickDelay == par1ItemStack.getTagCompound().getInteger("worldTimeDelay"))
            {
                this.setLPUsed(par1ItemStack, 0);
            }

            this.incrimentLPUSed(par1ItemStack, buildBridge(par2World, par3EntityPlayer));
        }
    }

    /**
     * Puts phantom blocks under the feet and keeps the ones that are there. The server alone does it: the client can not know where it is
     * forbidden and would let the player walk on nothing.
     *
     * @return LP to pay, about one for two new blocks
     */
    private int buildBridge(World world, EntityPlayer player)
    {
        if (world.isRemote || !player.onGround && !player.isSneaking())
        {
            return 0;
        }

        int range = 2;
        int posX = (int) Math.round(player.posX - 0.5f);
        int posY = (int) player.posY - (player.isSneaking() ? 2 : 1);
        int posZ = (int) Math.round(player.posZ - 0.5f);
        List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(posX - range - 1, posY, posZ - range - 1, posX + range + 2, posY + 1, posZ + range + 2));
        int cost = 0;

        //From the feet outwards, so that the limit of questions leaves out the edge first
        for (int ring = 0; ring <= range; ring++)
        {
            for (int ix = posX - ring; ix <= posX + ring; ix++)
            {
                for (int iz = posZ - ring; iz <= posZ + ring; iz++)
                {
                    if (Math.max(Math.abs(ix - posX), Math.abs(iz - posZ)) != ring || isOccupied(entities, player, ix, posY, iz))
                    {
                        continue;
                    }

                    if (placeOrProlong(world, player, ix, posY, iz) && world.rand.nextInt(2) == 0)
                    {
                        cost++;
                    }
                }
            }
        }

        return cost;
    }

    /** Nobody may be walled in: a block in the cell of a head suffocates. Others get some room, the server sees them a bit behind. */
    /** @return true if a new block of the bridge was placed */
    private static boolean placeOrProlong(World world, EntityPlayer player, int x, int y, int z)
    {
        String name = player.getCommandSenderName();

        if (world.getBlock(x, y, z) == ModBlocks.spectralBlock)
        {
            TileEntity tile = world.getTileEntity(x, y, z);
            //The bridge of another player goes away in its own time
            if (tile instanceof TESpectralBlock && name.equals(((TESpectralBlock) tile).getOwner()))
            {
                ((TESpectralBlock) tile).setDuration(100);
            }
            return false;
        }

        if (!world.isAirBlock(x, y, z) || !ClaimQuestions.BRIDGE.mayTouch(player, world, x, y, z) || !TESpectralBlock.createSpectralBlockAtLocation(world, x, y, z, 100))
        {
            return false;
        }
        ((TESpectralBlock) world.getTileEntity(x, y, z)).setOwner(name);
        return true;
    }

    private static boolean isOccupied(List<EntityLivingBase> entities, EntityPlayer holder, int x, int y, int z)
    {
        for (EntityLivingBase entity : entities)
        {
            double room = entity == holder ? 0 : 0.3;
            if (entity.boundingBox.expand(room, 0, room).intersectsWith(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1)))
            {
                return true;
            }
        }
        return false;
    }

    public int getLPUsed(ItemStack par1ItemStack)
    {
        if (par1ItemStack.getTagCompound() == null)
        {
            par1ItemStack.setTagCompound(new NBTTagCompound());
        }

        return par1ItemStack.getTagCompound().getInteger("LPUsed");
    }

    public void incrimentLPUSed(ItemStack par1ItemStack, int addedLP)
    {
        if (par1ItemStack.getTagCompound() == null)
        {
            par1ItemStack.setTagCompound(new NBTTagCompound());
        }

        par1ItemStack.getTagCompound().setInteger("LPUsed", par1ItemStack.getTagCompound().getInteger("LPUsed") + addedLP);
    }

    public void setLPUsed(ItemStack par1ItemStack, int newLP)
    {
        if (par1ItemStack.getTagCompound() == null)
        {
            par1ItemStack.setTagCompound(new NBTTagCompound());
        }

        par1ItemStack.getTagCompound().setInteger("LPUsed", newLP);
    }

    @Override
    public void onArmourUpdate(World world, EntityPlayer player, ItemStack thisItemStack)
    {
        buildBridge(world, player);
    }

    @Override
    public boolean isUpgrade()
    {
        return true;
    }

    @Override
    public int getEnergyForTenSeconds()
    {
        return 100;
    }
}
