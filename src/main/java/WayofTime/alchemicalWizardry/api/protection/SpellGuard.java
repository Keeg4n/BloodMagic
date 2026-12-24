package WayofTime.alchemicalWizardry.api.protection;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.IFluidBlock;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.spell.SpellSettings;

/**
 * {@link ClaimGuard} for complex spells. Their effects do not know who cast them, so the {@link SpellCast} working right now is kept here.
 * Without a cast everything is refused. Server thread only.
 */
public final class SpellGuard
{
    private static SpellCast current;

    private SpellGuard()
    {
    }

    /** Makes this cast the working one. The returned one has to be given back in finally. Server thread only. */
    public static SpellCast enter(SpellCast cast)
    {
        SpellCast last = current;
        current = cast;
        return last;
    }

    /** Ends the turn of a cast: takes the LP it owes and gives the turn back to the previous one. For finally. */
    public static void leave(SpellCast cast, SpellCast last)
    {
        current = last;
        cast.settle();
    }

    /** The soul network that pays for the working spell. */
    public static String getPayer()
    {
        return current == null ? "" : current.getPayer();
    }

    /** Takes LP for one part of the working spell: a block, an ore, an item. False if the network has run dry. */
    public static boolean charge(double price)
    {
        return current != null && current.charge(price);
    }

    /** Keeps the drops of the working spell to give them out together: hundreds of single items would lie around otherwise. */
    public static void keepDrops(List<ItemStack> items)
    {
        if (current != null)
        {
            current.getDrops().add(items);
        }
    }

    /** The drops of the working spell go to the player instead of the ground. */
    public static void useMagnet()
    {
        if (current != null)
        {
            current.getDrops().useMagnet();
        }
    }

    /** Drops everything the working spell has kept. */
    public static void giveDrops(World world, double x, double y, double z)
    {
        if (current != null && !world.isRemote)
        {
            current.getDrops().give(current.getCaster(), world, x, y, z);
        }
    }

    /** {@link #mayChange(World, int, int, int)} for a spell that pays for every changed block. */
    public static boolean mayChange(World world, int x, int y, int z, double price)
    {
        return current != null && current.canPay(price) && mayChange(world, x, y, z) && current.charge(price);
    }

    /**
     * May the working spell change this block, asked right before the change. Blocks with a tile entity and unbreakable ones never, others if
     * the caster may do it by hand and the cast has not used up its blocks.
     */
    public static boolean mayChange(World world, int x, int y, int z)
    {
        SpellCast cast = world.isRemote ? null : current;
        if (cast == null || !cast.mayAsk() || y < 0 || y >= world.getHeight() || !world.blockExists(x, y, z))
        {
            return false;
        }

        boolean empty = isReplaceable(world, x, y, z);
        if (!empty && isProtected(world, x, y, z))
        {
            return false;
        }

        EntityPlayer caster = cast.getCaster();
        return cast.countBlock(empty ? ClaimGuard.canPlace(caster, world, x, y, z) : ClaimGuard.canBreak(caster, world, x, y, z));
    }

    private static boolean isReplaceable(World world, int x, int y, int z)
    {
        Block block = world.getBlock(x, y, z);
        return block.isAir(world, x, y, z) || block instanceof BlockLiquid || block instanceof IFluidBlock;
    }

    private static boolean isProtected(World world, int x, int y, int z)
    {
        Block block = world.getBlock(x, y, z);
        return block.getBlockHardness(world, x, y, z) < 0 || block.hasTileEntity(world.getBlockMetadata(x, y, z));
    }

    /** May the working spell push, hurt or put an effect on this entity. */
    public static boolean mayAffect(Entity entity)
    {
        return current != null && canAffect(current.getCaster(), entity);
    }

    /** {@link ClaimGuard#canHarm} that also asks about item frames, carts, items and other things lying in a region. */
    public static boolean canAffect(EntityPlayer player, Entity entity)
    {
        if (entity.worldObj.isRemote)
        {
            return false;
        }
        return entity instanceof EntityLivingBase ? ClaimGuard.canHarm(player, entity) : canTouch(player, entity);
    }

    private static boolean canTouch(EntityPlayer player, Entity entity)
    {
        return ClaimGuard.canTouch(player, entity.worldObj, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY), MathHelper.floor_double(entity.posZ));
    }

    /**
     * Pulls a lying item into the player's inventory. An item with a long pickup delay is somebody's display and not loot.
     */
    public static void pullItem(EntityPlayer player, EntityItem item)
    {
        ItemStack stack = item.isDead ? null : item.getEntityItem();
        if (item.worldObj.isRemote || stack == null || stack.stackSize <= 0 || item.delayBeforeCanPickup > 40 || !canTouch(player, item))
        {
            return;
        }
        item.delayBeforeCanPickup = 0;
        item.onCollideWithPlayer(player);
    }

    /** Takes the LP of a complex spell. Without enough LP nothing is taken and there is no spell, unless the config lets health pay. */
    public static boolean pay(ItemStack stack, EntityPlayer player, int cost)
    {
        boolean paid = takeLP(stack, player, cost);
        if (paid && current != null)
        {
            current.setPaid();
        }
        return paid;
    }

    private static boolean takeLP(ItemStack stack, EntityPlayer player, int cost)
    {
        if (cost <= 0)
        {
            return true;
        }
        if (!SpellSettings.payWithHealth && !player.capabilities.isCreativeMode && SoulNetworkHandler.getCurrentEssence(SoulNetworkHandler.getOwnerName(stack)) < cost)
        {
            player.addChatMessage(new ChatComponentTranslation("message.complexspell.nolp", cost));
            return false;
        }
        return SoulNetworkHandler.syphonAndDamageFromNetwork(stack, player, cost);
    }
}
