package WayofTime.alchemicalWizardry.common.items;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.items.interfaces.IBindable;
import WayofTime.alchemicalWizardry.api.soulNetwork.LifeEssenceNetwork;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

public class EnergyItems extends Item implements IBindable
{
    private int energyUsed;

    public EnergyItems()
    {
        super();
        setCreativeTab(AlchemicalWizardry.tabBloodMagic);
    }

    protected void setEnergyUsed(int par1int)
    {
        this.energyUsed = par1int;
    }

    protected int getEnergyUsed()
    {
        return this.energyUsed;
    }

    protected void damagePlayer(World world, EntityPlayer player, int damage)
    {
        if (world != null)
        {
            double posX = player.posX;
            double posY = player.posY;
            double posZ = player.posZ;
            world.playSoundEffect((double) ((float) posX + 0.5F), (double) ((float) posY + 0.5F), (double) ((float) posZ + 0.5F), "random.fizz", 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
            float f = 1.0F;
            float f1 = f * 0.6F + 0.4F;
            float f2 = f * f * 0.7F - 0.5F;
            float f3 = f * f * 0.6F - 0.7F;
            for (int l = 0; l < 8; ++l)
            {
                world.spawnParticle("reddust", posX + Math.random() - Math.random(), posY + Math.random() - Math.random(), posZ + Math.random() - Math.random(), f1, f2, f3);
            }
        }
        for (int i = 0; i < damage; i++)
        {
            player.setHealth((player.getHealth() - 1));

            if (player.getHealth() <= 0.0005)
            {
                player.inventory.dropAllItems();
                break;
            }
        }
    }

    public static boolean syphonBatteries(ItemStack ist, EntityPlayer player, int damageToBeDone)
    {
        if (!player.worldObj.isRemote)
        {
            return SoulNetworkHandler.syphonAndDamageFromNetwork(ist, player, damageToBeDone);
        } else
        {
            World world = player.worldObj;
            if (world != null)
            {
                double posX = player.posX;
                double posY = player.posY;
                double posZ = player.posZ;

                SpellHelper.sendIndexedParticleToAllAround(world, posX, posY, posZ, 20, world.provider.dimensionId, 4, posX, posY, posZ);
                world.playSoundEffect((double) ((float) player.posX + 0.5F), (double) ((float) player.posY + 0.5F), (double) ((float) player.posZ + 0.5F), "random.fizz", 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
            }
        }
        return true;
    }

    @Deprecated
    public static boolean syphonWhileInContainer(ItemStack ist, int damageToBeDone)
    {
        if (ist.getTagCompound() != null && !(ist.getTagCompound().getString("ownerName").equals("")))
        {
            String ownerName = ist.getTagCompound().getString("ownerName");

            if (MinecraftServer.getServer() == null)
            {
                return false;
            }

            LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

            if (data.currentEssence >= damageToBeDone)
            {
                data.currentEssence -= damageToBeDone;
                data.markDirty();
                return true;
            }
        }

        return false;
    }

    public static boolean canSyphonInContainer(ItemStack ist, int damageToBeDone)
    {
        if (ist.getTagCompound() != null && !(ist.getTagCompound().getString("ownerName").equals("")))
        {
            String ownerName = ist.getTagCompound().getString("ownerName");

            if (MinecraftServer.getServer() == null)
            {
                return false;
            }

            LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

            return data.currentEssence >= damageToBeDone;
        }

        return false;
    }

    public static void hurtPlayer(EntityPlayer user, int energySyphoned)
    {
        SoulNetworkHandler.hurtPlayer(user, energySyphoned);
    }

    /**
     * Called every tick for an item that can be switched on. Takes the LP once per period and switches the item off, without hurting anybody,
     * when the network is empty or the item is in the hands of another player.
     *
     * @return True if the item is on
     */
    public static boolean payUpkeep(ItemStack stack, EntityPlayer player, int cost, int period)
    {
        NBTTagCompound tag = stack.getTagCompound();

        if (tag == null || !tag.getBoolean("isActive"))
        {
            return false;
        }

        if (player.worldObj.isRemote)
        {
            return true;
        }

        boolean due = player.worldObj.getTotalWorldTime() % period == tag.getInteger("worldTimeDelay") && !player.capabilities.isCreativeMode;

        if (!SoulNetworkHandler.mayUse(stack, player) || due && !SoulNetworkHandler.syphonPassively(stack, player, cost))
        {
            tag.setBoolean("isActive", false);
            stack.setItemDamage(stack.getMaxDamage());
            return false;
        }

        return true;
    }

    public static boolean syphonAndDamageWhileInContainer(ItemStack ist, EntityPlayer player, int damageToBeDone)
    {
        if (!syphonWhileInContainer(ist, damageToBeDone))
        {
            hurtPlayer(player, damageToBeDone);
        }

        return true;
    }

    //Global static methods
    public static boolean checkAndSetItemOwner(ItemStack item, EntityPlayer player)
    {
        return !SpellHelper.isFakePlayer(player) && SoulNetworkHandler.checkAndSetItemPlayer(item, player) && SoulNetworkHandler.checkMayUse(item, player);
    }

    public static void setItemOwner(ItemStack item, String ownerName)
    {
        if (item.getTagCompound() == null)
        {
            item.setTagCompound(new NBTTagCompound());
        }

        item.getTagCompound().setString("ownerName", ownerName);
    }

    public static void checkAndSetItemOwner(ItemStack item, String ownerName)
    {
        if (item.getTagCompound() == null)
        {
            item.setTagCompound(new NBTTagCompound());
        }

        if (item.getTagCompound().getString("ownerName").equals(""))
        {
            item.getTagCompound().setString("ownerName", ownerName);
        }
    }

    public static String getOwnerName(ItemStack item)
    {
        if (item.getTagCompound() == null)
        {
            item.setTagCompound(new NBTTagCompound());
        }

        return item.getTagCompound().getString("ownerName");
    }

    @Deprecated
    public static void drainPlayerNetwork(EntityPlayer player, int damageToBeDone)
    {
        String ownerName = SpellHelper.getUsername(player);

        if (MinecraftServer.getServer() == null)
        {
            return;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        if (data.currentEssence >= damageToBeDone)
        {
            data.currentEssence -= damageToBeDone;
            data.markDirty();
        } else
        {
            hurtPlayer(player, damageToBeDone);
        }
    }

    @Deprecated
    public static int getCurrentEssence(String ownerName)
    {
        if (MinecraftServer.getServer() == null)
        {
            return 0;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        return data.currentEssence;
    }

    @Deprecated
    public static void setCurrentEssence(String ownerName, int amount)
    {
        if (MinecraftServer.getServer() == null)
        {
            return;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        data.currentEssence = amount;
        data.markDirty();
    }

    @Deprecated
    public static void addEssenceToMaximum(String ownerName, int amount, int maximum)
    {
        if (MinecraftServer.getServer() == null)
        {
            return;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        if (data.currentEssence >= maximum)
        {
            return;
        }

        data.currentEssence = Math.min(maximum, data.currentEssence + amount);
        data.markDirty();
    }
}
