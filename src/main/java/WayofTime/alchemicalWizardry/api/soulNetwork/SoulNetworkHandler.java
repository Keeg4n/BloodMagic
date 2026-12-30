package WayofTime.alchemicalWizardry.api.soulNetwork;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.util.ChatComponentTranslation;
import WayofTime.alchemicalWizardry.api.event.AddToNetworkEvent;
import WayofTime.alchemicalWizardry.api.event.ItemBindEvent;
import WayofTime.alchemicalWizardry.api.event.ItemDrainInContainerEvent;
import WayofTime.alchemicalWizardry.api.event.ItemDrainNetworkEvent;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.Event.Result;

public class SoulNetworkHandler
{
    /** Items bound to this name share one network and may be used by everybody. */
    public static final String SERVER_WIDE_NETWORK = "Server-wide Soul Network";

    /** Health paid for missing LP. Armour, potions and the absorption hearts do not help against it. */
    public static final DamageSource LP_DAMAGE = new DamageSource("bloodmagic.lp").setDamageBypassesArmor().setDamageIsAbsolute();

    private static final String FOREIGN_MESSAGE_TIME = "BMForeignItemMessage";

    public static boolean syphonFromNetworkWhileInContainer(ItemStack ist, int damageToBeDone)
    {
    	String ownerName = "";
    	if (ist.getTagCompound() != null && !(ist.getTagCompound().getString("ownerName").equals("")))
        {
            ownerName = ist.getTagCompound().getString("ownerName");
        }
    	
    	ItemDrainInContainerEvent event = new ItemDrainInContainerEvent(ist, ownerName, damageToBeDone);
    	
    	if(MinecraftForge.EVENT_BUS.post(event) || event.getResult() == Result.DENY)
    	{
    		return false;
    	}
    	
    	return syphonFor(ist, event.ownerNetwork, event.drainAmount) >= damageToBeDone;
    }
    
    public static int getCurrentMaxOrb(String ownerName)
    {
    	if (MinecraftServer.getServer() == null)
        {
            return 0;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        return data.maxOrb;
    }
    
    public static void setMaxOrbToMax(String ownerName, int maxOrb)
    {
    	if (MinecraftServer.getServer() == null)
        {
            return;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);
        
        data.maxOrb = Math.max(maxOrb, data.maxOrb);
        data.markDirty();
    }
    
    public static int getMaximumForOrbTier(int maxOrb)
    {
    	switch(maxOrb)
    	{
    	case 1:
    		return 5000;
    	case 2:
    		return 25000;
    	case 3:
    		return 150000;
    	case 4:
    		return 1000000;
    	case 5:
    		return 10000000;
    	case 6:
    		return 30000000;
    	default: 
    		return 1;
    	}
    }

    public static int syphonFromNetwork(ItemStack ist, int damageToBeDone)
    {
        if (ist.getTagCompound() != null && !(ist.getTagCompound().getString("ownerName").equals("")))
        {
            String ownerName = ist.getTagCompound().getString("ownerName");

            return syphonFor(ist, ownerName, damageToBeDone);
        }
        return 0;
    }

    /** Takes the LP and writes them down for this item. */
    private static int syphonFor(ItemStack ist, String ownerName, int amount)
    {
        boolean begun = NetworkJournal.begin(NetworkJournal.sourceOf(ist));
        try
        {
            return syphonFromNetwork(ownerName, amount);
        } finally
        {
            NetworkJournal.end(begun);
        }
    }

    public static int syphonFromNetwork(String ownerName, int damageToBeDone)
    {
        if (MinecraftServer.getServer() == null)
        {
            return 0;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        if (data.currentEssence >= damageToBeDone)
        {
            data.currentEssence -= damageToBeDone;
            data.markDirty();
            NetworkJournal.record(ownerName, damageToBeDone);
            return damageToBeDone;
        }

        return 0;
    }

    /**
     * Master method used to syphon from the player's network, and will damage them accordingly if they do not have enough LP.
     * Does not drain on the client side.
     *
     * @param ist            Owned itemStack
     * @param player         Player using the item
     * @param drain
     * @return True if the action should be executed and false if it should not. Always returns false if client-sided.
     */
    public static boolean syphonAndDamageFromNetwork(ItemStack ist, EntityPlayer player, int drain)
    {
        if (player.worldObj.isRemote) 
        {
            return false;
        }
        
        if (ist.getTagCompound() != null && !(ist.getTagCompound().getString("ownerName").equals("")))
        {
            String ownerName = ist.getTagCompound().getString("ownerName");
            
            ItemDrainNetworkEvent event = new ItemDrainNetworkEvent(player, ownerName, ist, drain);
            
            if(MinecraftForge.EVENT_BUS.post(event))
            {
            	return false;
            }
            
            int drainAmount = syphonFor(ist, event.ownerNetwork, event.drainAmount);
            if((drainAmount == 0 || event.shouldDamage) && !drainHealth(player, event.damageAmount))
            {
            	return false;
            }
            
            return (event.getResult() != Event.Result.DENY); //The event has been told to prevent the action but allow all repercussions of using the item.
        }

        int amount = SoulNetworkHandler.syphonFromNetwork(ist, drain);

        return drainHealth(player, healthForMissingLP(drain - amount));
    }

    /**
     * The upkeep of an item that works by itself. Unlike a deliberate use it never hurts the holder.
     *
     * @return False if the network of the owner did not pay and the item has to stop. Always true if client-sided.
     */
    public static boolean syphonPassively(ItemStack ist, EntityPlayer player, int drain)
    {
        if (player.worldObj.isRemote)
        {
            return true;
        }

        if (!mayUse(ist, player))
        {
            return false;
        }

        ItemDrainNetworkEvent event = new ItemDrainNetworkEvent(player, getOwnerName(ist), ist, drain);

        if (MinecraftForge.EVENT_BUS.post(event) || event.getResult() == Event.Result.DENY)
        {
            return false;
        }

        return event.drainAmount <= 0 || syphonFor(ist, event.ownerNetwork, event.drainAmount) > 0 || player.capabilities.isCreativeMode;
    }
    
    public static boolean syphonAndDamageFromNetwork(String ownerName, EntityPlayer player, int damageToBeDone)
    {
        if (player.worldObj.isRemote)
        {
            return false;
        }

        World world = player.worldObj;
        if (world != null)
        {
            world.playSoundEffect((double) ((float) player.posX + 0.5F), (double) ((float) player.posY + 0.5F), (double) ((float) player.posZ + 0.5F), "random.fizz", 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
        }
        
        int amount = SoulNetworkHandler.syphonFromNetwork(ownerName, damageToBeDone);

        return drainHealth(player, healthForMissingLP(damageToBeDone - amount));
    }

    public static boolean canSyphonFromOnlyNetwork(ItemStack ist, int damageToBeDone)
    {
        if (ist.getTagCompound() != null && !(ist.getTagCompound().getString("ownerName").equals("")))
        {
            String ownerName = ist.getTagCompound().getString("ownerName");

            return canSyphonFromOnlyNetwork(ownerName, damageToBeDone);
        }

        return false;
    }

    public static boolean canSyphonFromOnlyNetwork(String ownerName, int damageToBeDone)
    {
        if (MinecraftServer.getServer() == null)
        {
            return false;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        return data.currentEssence >= damageToBeDone;
    }

    public static int getCurrentEssence(String ownerName)
    {
        if (MinecraftServer.getServer() == null)
        {
            return 0;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        return data.currentEssence;
    }

    public static void setCurrentEssence(String ownerName, int essence)
    {
        if (MinecraftServer.getServer() == null)
        {
            return;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(ownerName);

        data.currentEssence = essence;
        data.markDirty();
    }

    /**
     * A method to add to an owner's network up to a maximum value.
     *
     * @param ownerName
     * @param addedEssence
     * @param maximum
     * @return amount added to the network
     */
    public static int addCurrentEssenceToMaximum(String ownerName, int addedEssence, int maximum)
    {
    	AddToNetworkEvent event = new AddToNetworkEvent(ownerName, addedEssence, maximum);
    	
    	if(MinecraftForge.EVENT_BUS.post(event))
    	{
    		return 0;
    	}
    	
        if (MinecraftServer.getServer() == null)
        {
            return 0;
        }

        LifeEssenceNetwork data = LifeEssenceNetwork.load(event.ownerNetwork);

        int currEss = data.currentEssence;

        if (currEss >= event.maximum)
        {
            return 0;
        }

        int newEss = Math.min(event.maximum, currEss + event.addedAmount);
        if(event.getResult() != Event.Result.DENY)
        {
            data.currentEssence = newEss;
            data.markDirty();
        }

        return newEss - currEss;
    }

    public static void hurtPlayer(EntityPlayer user, int energySyphoned)
    {
        drainHealth(user, healthForMissingLP(energySyphoned));
    }
    
    public static void hurtPlayer(EntityPlayer user, float damage)
    {
        drainHealth(user, damage);
    }

    /** One health point for every started 100 LP. */
    private static float healthForMissingLP(int missing)
    {
        return missing > 0 ? (missing + 99) / 100 : 0;
    }

    /**
     * Takes health for missing LP as normal damage, so other mods see it and the death message is right.
     *
     * @return False if the player should have paid but did not, for example in a protected region.
     */
    public static boolean drainHealth(EntityPlayer player, float damage)
    {
        if (damage <= 0 || player.capabilities.isCreativeMode)
        {
            return true;
        }

        if (player.worldObj.isRemote || player.getHealth() <= 0)
        {
            return false;
        }

        float health = player.getHealth();
        float absorption = player.getAbsorptionAmount();
        int resistantTime = player.hurtResistantTime;

        //The price is neither skipped in the moment after a hit nor gives such a moment itself
        player.hurtResistantTime = 0;
        player.setAbsorptionAmount(0);
        player.attackEntityFrom(LP_DAMAGE, damage);
        player.hurtResistantTime = resistantTime;

        boolean paid = player.getHealth() < health;
        if (player.getHealth() > 0)
        {
            player.setAbsorptionAmount(absorption);
        }
        return paid;
    }

    /**
     * Items without an owner, the ones of the player and the server-wide ones. An admin can allow the items of other players as well.
     */
    public static boolean mayUse(ItemStack item, EntityPlayer player)
    {
        String owner = getOwnerName(item);
        return owner.equals("") || owner.equals(getUsername(player)) || owner.equals(SERVER_WIDE_NETWORK) || AlchemicalWizardry.allowForeignItems;
    }

    /**
     * Same as mayUse, but tells the player why nothing happens. Not more than once in two seconds, a held mouse button asks every few ticks.
     */
    public static boolean checkMayUse(ItemStack item, EntityPlayer player)
    {
        if (mayUse(item, player))
        {
            return true;
        }

        if (!player.worldObj.isRemote)
        {
            long now = player.worldObj.getTotalWorldTime();
            long last = player.getEntityData().getLong(FOREIGN_MESSAGE_TIME);
            if (last == 0 || now < last || now - last >= 40)
            {
                player.getEntityData().setLong(FOREIGN_MESSAGE_TIME, now);
                player.addChatMessage(new ChatComponentTranslation("message.bounditem.foreign", getOwnerName(item)));
            }
        }
        return false;
    }

    public static void checkAndSetItemOwner(ItemStack item, EntityPlayer player)
    {
        checkAndSetItemPlayer(item, player);
    }

    public static boolean checkAndSetItemPlayer(ItemStack item, EntityPlayer player)
    {
        if (item.hasTagCompound() && !item.getTagCompound().getString("ownerName").equals("")) return true;

        ItemBindEvent event = new ItemBindEvent(player, SoulNetworkHandler.getUsername(player), item);

        if(!MinecraftForge.EVENT_BUS.post(event))
        {
            if (!item.hasTagCompound())
            {
                item.setTagCompound(new NBTTagCompound());
            }
            item.getTagCompound().setString("ownerName", event.key);
            return true;
        }
        return false;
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

    public static String getUsername(EntityPlayer player)
    {
        return player.getCommandSenderName();
    }

    public static EntityPlayer getPlayerForUsername(String str)
    {
        if (MinecraftServer.getServer() == null)
        {
            return null;
        }
        return MinecraftServer.getServer().getConfigurationManager().func_152612_a(str);
    }

    public static void causeNauseaToPlayer(ItemStack stack)
    {
        if (stack.getTagCompound() != null && !(stack.getTagCompound().getString("ownerName").equals("")))
        {
            String ownerName = stack.getTagCompound().getString("ownerName");

            SoulNetworkHandler.causeNauseaToPlayer(ownerName);
        }
    }

    public static void causeNauseaToPlayer(String ownerName)
    {
        EntityPlayer entityOwner = SoulNetworkHandler.getPlayerForUsername(ownerName);

        if (entityOwner == null)
        {
            return;
        }

        // rituals ask for it every tick, every new effect is a packet
        PotionEffect nausea = entityOwner.getActivePotionEffect(Potion.confusion);
        if (nausea == null || nausea.getDuration() <= 60)
        {
            entityOwner.addPotionEffect(new PotionEffect(Potion.confusion.id, 80));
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
}
