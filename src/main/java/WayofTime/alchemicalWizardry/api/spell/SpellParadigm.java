package WayofTime.alchemicalWizardry.api.spell;

import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagCompound;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.protection.Cooldown;

public abstract class SpellParadigm
{
    protected List<SpellEffect> bufferedEffectList = new LinkedList();
    /** Samples of what the spell throws away instead of dropping, from the chest on the paradigm block. Null - there is no chest. */
    protected List<ItemStack> filter;

    public void setFilter(List<ItemStack> filter)
    {
        this.filter = filter;
    }

    /** Ticks before this spell may be cast again: the longest wait of its effects. */
    public int getCooldownLeft(EntityPlayer player)
    {
        int left = 0;
        for (SpellEffect effect : bufferedEffectList)
        {
            left = Math.max(left, Cooldown.ofEffect(this.keyOf(effect)).left(player));
        }
        return left;
    }

    /** Starts the pause of every effect that has one. */
    public void startCooldown(EntityPlayer player)
    {
        for (SpellEffect effect : bufferedEffectList)
        {
            int ticks = SpellLevels.cooldownOf(this.keyOf(effect), effect.getPowerEnhancements());
            if (ticks > 0)
            {
                Cooldown.ofEffect(this.keyOf(effect)).start(player, ticks);
            }
        }
    }

    private String keyOf(SpellEffect effect)
    {
        return SpellSettings.keyOf(this.getClass(), effect.type, effect.modifier);
    }

    /** Is the item among the samples. */
    public static boolean isFiltered(List<ItemStack> filter, ItemStack item)
    {
        if (filter != null && item != null)
        {
            for (ItemStack sample : filter)
            {
                if (sample.isItemEqual(item))
                {
                    return true;
                }
            }
        }
        return false;
    }

    public static NBTTagList writeFilter(List<ItemStack> filter)
    {
        NBTTagList list = new NBTTagList();
        for (ItemStack sample : filter)
        {
            list.appendTag(sample.writeToNBT(new NBTTagCompound()));
        }
        return list;
    }

    /** Null if nothing was written. */
    public static List<ItemStack> readFilter(NBTTagCompound tag, String key)
    {
        if (!tag.hasKey(key))
        {
            return null;
        }
        List<ItemStack> filter = new LinkedList<ItemStack>();
        NBTTagList list = tag.getTagList(key, 10);
        for (int i = 0; i < list.tagCount(); i++)
        {
            ItemStack sample = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
            if (sample != null)
            {
                filter.add(sample);
            }
        }
        return filter;
    }

    public void addBufferedEffect(SpellEffect effect)
    {
        if (effect != null)
        {
            this.bufferedEffectList.add(effect);
        }
    }

    public void modifyBufferedEffect(ComplexSpellModifier modifier)
    {
        SpellEffect effect = this.getBufferedEffect();
        if (effect != null)
        {
            effect.modifyEffect(modifier);
        }
    }

    public void applyEnhancement(SpellEnhancement enh)
    {
        if (enh != null)
        {
            if (bufferedEffectList.isEmpty())
            {
                this.enhanceParadigm(enh);
            } else
            {
                SpellEffect effect = this.getBufferedEffect();
                if (effect != null)
                {
                    effect.enhanceEffect(enh);
                }
            }
        }

    }

    public abstract void enhanceParadigm(SpellEnhancement enh);

    public abstract void castSpell(World world, EntityPlayer entityPlayer, ItemStack itemStack);

    public void applySpellEffect(SpellEffect effect)
    {
        effect.modifyParadigm(this);
    }

    public void applyAllSpellEffects()
    {
        for (SpellEffect effect : bufferedEffectList)
        {
            this.applySpellEffect(effect);
        }
    }

    /**
     * Takes out the effects switched off in the config, they cost nothing. Returns false if there is no spell to cast after that.
     */
    public boolean checkSettings(EntityPlayer player)
    {
        if (SpellSettings.maxEffects > 0 && bufferedEffectList.size() > SpellSettings.maxEffects)
        {
            player.addChatMessage(new ChatComponentTranslation("message.complexspell.toomany", SpellSettings.maxEffects));
            return false;
        }

        boolean dropped = false;
        for (Iterator<SpellEffect> iterator = bufferedEffectList.iterator(); iterator.hasNext(); )
        {
            SpellEffect effect = iterator.next();
            if (SpellSettings.isDisabled(this.getClass(), effect))
            {
                iterator.remove();
                dropped = true;
                player.addChatMessage(new ChatComponentTranslation("message.complexspell.disabled", SpellSettings.keyOf(this.getClass(), effect.type, effect.modifier)));
            }
        }

        return !dropped || !bufferedEffectList.isEmpty();
    }

    public SpellEffect getBufferedEffect()
    {
        if (bufferedEffectList.isEmpty())
        {
            return null;
        } else
        {
            return bufferedEffectList.get(bufferedEffectList.size() - 1);
        }
    }

    public int getTotalCost()
    {
        int cost = 0;
        if (this.bufferedEffectList != null && !this.bufferedEffectList.isEmpty())
        {
        	for(SpellEffect effect : bufferedEffectList)
        	{
        		cost += effect.getCostOfEffect(this);
        	}

            return (int) (cost * Math.sqrt(this.bufferedEffectList.size()));
        }

        return getDefaultCost();
    }

    public abstract int getDefaultCost();

    public int getBufferedEffectPower()
    {
        SpellEffect eff = this.getBufferedEffect();

        if (eff != null)
        {
            return eff.getPowerEnhancements();
        }

        return 0;
    }

    public int getBufferedEffectCost()
    {
        SpellEffect eff = this.getBufferedEffect();

        if (eff != null)
        {
            return eff.getCostEnhancements();
        }

        return 0;
    }

    public int getBufferedEffectPotency()
    {
        SpellEffect eff = this.getBufferedEffect();

        if (eff != null)
        {
            return eff.getPotencyEnhancements();
        }

        return 0;
    }
}
