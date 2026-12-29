package WayofTime.alchemicalWizardry.common.tileEntity;

import WayofTime.alchemicalWizardry.api.protection.SpellCast;
import WayofTime.alchemicalWizardry.api.spell.SpellSettings;
import net.minecraft.util.ChatComponentTranslation;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.inventory.IInventory;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigm;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigmMelee;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigmProjectile;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigmSelf;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigmTool;
import WayofTime.alchemicalWizardry.api.tile.ISpellParadigmTile;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;

public class TESpellParadigmBlock extends TESpellBlock implements ISpellParadigmTile
{
    public SpellParadigm getSpellParadigm()
    {
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        switch (meta)
        {
            case 0:
                return new SpellParadigmProjectile();
            case 1:
                return new SpellParadigmSelf();
            case 2:
                return new SpellParadigmMelee();
            case 3:
                return new SpellParadigmTool();
        }
        return new SpellParadigmSelf();
    }

    @Override
    protected void applySpellChange(SpellParadigm parad)
    {

    }

    public boolean canInputRecieve()
    {
        return false;
    }

    @Override
    public void castSpell(World world, EntityPlayer entity, ItemStack spellCasterStack)
    {
        SpellParadigm parad = this.getSpellParadigm();
        this.modifySpellParadigm(parad);
        if (!parad.checkSettings(entity))
        {
            return;
        }
        int left = parad.getCooldownLeft(entity);
        if (left > 0)
        {
            //A short wait is not told, holding the button would fill the chat otherwise
            if (left > SpellSettings.cooldownTicks)
            {
                entity.addChatMessage(new ChatComponentTranslation("message.complexspell.wait", (left + 19) / 20));
            }
            return;
        }

        parad.applyAllSpellEffects();

        parad.setFilter(this.getFilter());

        SpellCast cast = new SpellCast(entity, 0, SoulNetworkHandler.getOwnerName(spellCasterStack));
        SpellCast last = SpellGuard.enter(cast);
        try
        {
            parad.castSpell(world, entity, spellCasterStack);
        } finally
        {
            SpellGuard.leave(cast, last);
        }
        if (cast.isPaid())
        {
            parad.startCooldown(entity);
        }
    }

    /** Samples from the chest on top of this block, null if there is none or it is empty: then the list of the config works. */
    private List<ItemStack> getFilter()
    {
        TileEntity above = worldObj.getTileEntity(xCoord, yCoord + 1, zCoord);
        if (!(above instanceof IInventory))
        {
            return null;
        }
        IInventory chest = (IInventory) above;
        List<ItemStack> samples = new ArrayList<ItemStack>();
        for (int i = 0; i < chest.getSizeInventory() && samples.size() < 27; i++)
        {
            ItemStack stack = chest.getStackInSlot(i);
            if (stack != null && stack.getItem() != null)
            {
                samples.add(new ItemStack(stack.getItem(), 1, stack.getItemDamage()));
            }
        }
        return samples.isEmpty() ? null : samples;
    }

    @Override
    public String getResourceLocationForMeta(int meta)
    {
        switch (meta)
        {
            case 0:
                return "alchemicalwizardry:textures/models/SpellParadigmProjectile.png";
            case 1:
                return "alchemicalwizardry:textures/models/SpellParadigmSelf.png";
            case 2:
                return "alchemicalwizardry:textures/models/SpellParadigmMelee.png";
            case 3:
                return "alchemicalwizardry:textures/models/SpellParadigmTool.png";
        }
        return "alchemicalwizardry:textures/models/SpellParadigmProjectile.png";
    }

    @Override
    public void setInputDirection(ForgeDirection direction)
    {

    }

    @Override
    public ForgeDirection getInputDirection()
    {
        return ForgeDirection.UNKNOWN;
    }
}
