package WayofTime.alchemicalWizardry.common.items.sigil;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.items.interfaces.ArmourUpgrade;
import WayofTime.alchemicalWizardry.api.items.interfaces.IHolding;
import WayofTime.alchemicalWizardry.api.items.interfaces.ISigil;
import WayofTime.alchemicalWizardry.api.soulNetwork.NetworkJournal;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.SourceNames;
import WayofTime.alchemicalWizardry.common.items.EnergyItems;
import WayofTime.alchemicalWizardry.common.items.sigil.holding.SigilOfHolding;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

public class SigilSeer extends Item implements IHolding, ArmourUpgrade, ISigil
{
    private static final int SHOWN_EXPENSES = 8;

    public SigilSeer()
    {
        super();
        this.maxStackSize = 1;
        setCreativeTab(AlchemicalWizardry.tabBloodMagic);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister)
    {
        this.itemIcon = iconRegister.registerIcon("AlchemicalWizardry:SeerSigil");
    }

    @Override
    public void addInformation(ItemStack par1ItemStack, EntityPlayer par2EntityPlayer, List par3List, boolean par4)
    {
        par3List.add(StatCollector.translateToLocal("tooltip.seersigil.desc"));
        par3List.add(StatCollector.translateToLocal("tooltip.seersigil.ritual"));
        par3List.add(StatCollector.translateToLocal("tooltip.seersigil.journal"));

        if (!(par1ItemStack.getTagCompound() == null))
        {
            par3List.add(StatCollector.translateToLocal("tooltip.owner.currentowner") + " " + par1ItemStack.getTagCompound().getString("ownerName"));
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer)
    {
        if (!EnergyItems.checkAndSetItemOwner(par1ItemStack, par3EntityPlayer) || par3EntityPlayer.worldObj.isRemote)
        {
            return par1ItemStack;
        }

        if (par3EntityPlayer.isSneaking())
        {
            tellExpenses(par3EntityPlayer, SoulNetworkHandler.getOwnerName(par1ItemStack));
        }

        return par1ItemStack;
    }

    /** Also when it is the chosen sigil in a Sigil of Holding. */
    public static boolean isHeldBy(EntityPlayer player)
    {
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() instanceof SigilOfHolding)
        {
            held = SigilOfHolding.getCurrentSigil(held);
        }
        return held != null && held.getItem() instanceof SigilSeer;
    }

    private static void tellExpenses(EntityPlayer player, String owner)
    {
        player.addChatMessage(new ChatComponentTranslation("message.journal.network", owner, SoulNetworkHandler.getCurrentEssence(owner)));

        List<NetworkJournal.Expense> expenses = NetworkJournal.expensesOf(owner);
        if (expenses.isEmpty())
        {
            player.addChatMessage(new ChatComponentTranslation("message.journal.empty", NetworkJournal.MINUTES));
            return;
        }

        long total = 0;
        for (NetworkJournal.Expense expense : expenses)
        {
            total += expense.lp;
        }
        player.addChatMessage(new ChatComponentTranslation("message.journal.total", NetworkJournal.MINUTES, total, total / NetworkJournal.MINUTES));

        for (NetworkJournal.Expense expense : expenses.subList(0, Math.min(SHOWN_EXPENSES, expenses.size())))
        {
            player.addChatMessage(new ChatComponentTranslation("message.journal.line", SourceNames.source(expense.source), expense.lp, expense.lp * 100 / total));
        }
        if (expenses.size() > SHOWN_EXPENSES)
        {
            player.addChatMessage(new ChatComponentTranslation("message.journal.more", expenses.size() - SHOWN_EXPENSES));
        }
    }

    @Override
    public void onArmourUpdate(World world, EntityPlayer player, ItemStack thisItemStack)
    {
    }

    @Override
    public boolean isUpgrade()
    {
        return false;
    }

    @Override
    public int getEnergyForTenSeconds()
    {
        return 0;
    }
}
