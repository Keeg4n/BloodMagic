package WayofTime.alchemicalWizardry.common.items.armour;

import java.util.Arrays;
import java.util.Collection;

import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.ModItems;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.items.EnergySword;
import WayofTime.alchemicalWizardry.common.items.ItemBloodLetterPack;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The Blood Letter's Pack as an upgrade of worn Bound Armour. It turns spare health of the wearer into LP, and the bound tools bring blood
 * back: the sword from hostile mobs, the others a part of the price of the blocks they are made for. Everything goes into the network of
 * the wearer and never above the capacity of the best orb.
 */
public final class BloodPackLink
{
    private static final int SECOND = 20;
    private static final int MINUTE = 60 * SECOND;
    private static final int LP_PER_HEALTH = 100;
    private static final int STORED_LP_PER_SECOND = 500;

    private static final String TAG = "BloodPackLink";
    private static final String WORKED_AT = "workedAt";
    private static final String HURT_AT = "hurtAt";
    private static final String MINUTE_START = "minuteStart";
    private static final String MINUTE_LP = "minuteLP";

    private static final Collection<Material> STONE = Arrays.asList(Material.rock);
    private static final Collection<Material> WOOD = Arrays.asList(Material.wood);
    private static final Collection<Material> EARTH = Arrays.asList(Material.ground, Material.grass, Material.sand, Material.clay, Material.snow, Material.craftedSnow);

    /** Called every tick for every pack in the worn armour, only the first one works. */
    public static void tick(EntityPlayer player)
    {
        long now = player.worldObj.getTotalWorldTime();
        NBTTagCompound state = getState(player);
        if (player.worldObj.isRemote || state.getLong(WORKED_AT) == now)
        {
            return;
        }
        state.setLong(WORKED_AT, now);

        if (now % SECOND == 0 && !player.capabilities.isCreativeMode && !isWithin(state, HURT_AT, now, AlchemicalWizardry.bloodPackPause)
                && player.getHealth() - 1 >= player.getMaxHealth() * AlchemicalWizardry.bloodPackHealth && getFreeSpace(player) >= LP_PER_HEALTH)
        {
            player.setHealth(player.getHealth() - 1);
            addToNetwork(player, LP_PER_HEALTH);
        }
    }

    /** Blood that the pack has collected before it was put into the armour. */
    static void pourStored(BoundArmour armour, ItemStack armourStack, EntityPlayer player)
    {
        if (player.worldObj.isRemote || player.worldObj.getTotalWorldTime() % SECOND != 0 || !isWorking(player))
        {
            return;
        }
        ItemStack[] upgrades = armour.getInternalInventory(armourStack);
        if (upgrades == null)
        {
            return;
        }
        for (ItemStack upgrade : upgrades)
        {
            if (upgrade != null && upgrade.getItem() instanceof ItemBloodLetterPack && pourFrom(upgrade, player))
            {
                armour.saveInternalInventory(armourStack, upgrades);
                return;
            }
        }
    }

    private static boolean pourFrom(ItemStack packStack, EntityPlayer player)
    {
        ItemBloodLetterPack pack = (ItemBloodLetterPack) packStack.getItem();
        int stored = pack.getStoredLP(packStack);
        int poured = addToNetwork(player, Math.min(stored, STORED_LP_PER_SECOND));
        pack.setStoredLP(packStack, stored - poured);
        return poured > 0;
    }

    /** True if this tool gets blood from this material. */
    public static boolean isOwnMaterial(Item tool, Material material)
    {
        return tool == ModItems.boundPickaxe && STONE.contains(material) || tool == ModItems.boundAxe && WOOD.contains(material)
                || tool == ModItems.boundShovel && EARTH.contains(material);
    }

    /** Gives back a part of the LP that were paid for blocks. It is always less than the price, so digging never pays for itself. */
    public static void refund(EntityPlayer player, int paid)
    {
        if (!player.worldObj.isRemote && !player.capabilities.isCreativeMode && isWorking(player))
        {
            addToNetwork(player, (int) (paid * AlchemicalWizardry.bloodPackRefund));
        }
    }

    @SubscribeEvent
    public void onWearerHurt(LivingHurtEvent event)
    {
        if (event.entityLiving instanceof EntityPlayerMP && event.source != SoulNetworkHandler.LP_DAMAGE && isWorking((EntityPlayer) event.entityLiving))
        {
            getState((EntityPlayer) event.entityLiving).setLong(HURT_AT, event.entityLiving.worldObj.getTotalWorldTime());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onMobHurt(LivingHurtEvent event)
    {
        if (!(event.entityLiving instanceof IMob) || !isSwordOfPlayer(event.source))
        {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.source.getEntity();
        float damage = Math.min(event.ammount, event.entityLiving.getHealth());
        if (damage > 0 && isWorking(player) && ClaimGuard.canHarm(player, event.entityLiving))
        {
            addWithinMinute(player, (int) (damage * AlchemicalWizardry.bloodPackSwordLP));
        }
    }

    private static boolean isSwordOfPlayer(DamageSource source)
    {
        if (!(source.getEntity() instanceof EntityPlayerMP) || source.getSourceOfDamage() != source.getEntity() || !"player".equals(source.getDamageType()))
        {
            return false;
        }
        ItemStack held = ((EntityPlayer) source.getEntity()).getHeldItem();
        return held != null && held.getItem() instanceof EnergySword && ((EnergySword) held.getItem()).getActivated(held);
    }

    private static void addWithinMinute(EntityPlayer player, int lp)
    {
        NBTTagCompound state = getState(player);
        long now = player.worldObj.getTotalWorldTime();
        if (!isWithin(state, MINUTE_START, now, MINUTE))
        {
            state.setLong(MINUTE_START, now);
            state.setInteger(MINUTE_LP, 0);
        }
        int before = state.getInteger(MINUTE_LP);
        int added = addToNetwork(player, Math.min(lp, AlchemicalWizardry.bloodPackSwordLimit - before));
        state.setInteger(MINUTE_LP, before + added);
    }

    private static int addToNetwork(EntityPlayer player, int lp)
    {
        return lp <= 0 ? 0 : SoulNetworkHandler.addCurrentEssenceToMaximum(SoulNetworkHandler.getUsername(player), lp, getCapacity(player));
    }

    private static int getFreeSpace(EntityPlayer player)
    {
        return getCapacity(player) - SoulNetworkHandler.getCurrentEssence(SoulNetworkHandler.getUsername(player));
    }

    private static int getCapacity(EntityPlayer player)
    {
        return SoulNetworkHandler.getMaximumForOrbTier(SoulNetworkHandler.getCurrentMaxOrb(SoulNetworkHandler.getUsername(player)));
    }

    /** The pack marks every tick in which the armour runs it, so there is no need to look through the armour for every hit and block. */
    private static boolean isWorking(EntityPlayer player)
    {
        return isWithin(getState(player), WORKED_AT, player.worldObj.getTotalWorldTime(), SECOND);
    }

    private static boolean isWithin(NBTTagCompound state, String key, long now, int ticks)
    {
        long passed = now - state.getLong(key);
        return state.hasKey(key) && passed >= 0 && passed < ticks;
    }

    private static NBTTagCompound getState(EntityPlayer player)
    {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(TAG))
        {
            data.setTag(TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(TAG);
    }
}
