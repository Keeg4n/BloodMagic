package WayofTime.alchemicalWizardry.api.protection;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentTranslation;
import WayofTime.alchemicalWizardry.api.soulNetwork.NetworkJournal;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.spell.SpellSettings;

/** One cast of a complex spell, one flight of its projectile or one block broken by its tool: who answers for it, what it may still do and owes. */
public final class SpellCast
{
    /** After so many refused blocks the spell stops asking: every question is an event for the region plugins. */
    private static final int MAX_REFUSALS = 128;

    private final EntityPlayer caster;
    private final String payer;
    private final DropPile drops = new DropPile();
    private int blocksLeft;
    private int refusalsLeft = MAX_REFUSALS;
    private double owed;
    private boolean poor;
    private boolean paid;

    /** @param payer the soul network that pays for the changed blocks */
    public SpellCast(EntityPlayer caster, int blocksChanged, String payer)
    {
        this.caster = caster;
        this.payer = payer == null || payer.isEmpty() ? SoulNetworkHandler.getUsername(caster) : payer;
        this.blocksLeft = SpellSettings.maxBlocksPerCast > 0 ? SpellSettings.maxBlocksPerCast - blocksChanged : Integer.MAX_VALUE;
    }

    public SpellCast(EntityPlayer caster)
    {
        this(caster, 0, null);
    }

    /** The spell was paid for and worked, it was not refused for missing LP. */
    public boolean isPaid()
    {
        return this.paid;
    }

    /** For the projectile, which continues after its chunk was unloaded. */
    public int getBlocksChanged()
    {
        return SpellSettings.maxBlocksPerCast > 0 ? SpellSettings.maxBlocksPerCast - this.blocksLeft : 0;
    }

    EntityPlayer getCaster()
    {
        return this.caster;
    }

    String getPayer()
    {
        return this.payer;
    }

    DropPile getDrops()
    {
        return this.drops;
    }

    void setPaid()
    {
        this.paid = true;
    }

    /** The cast has blocks left to change and was not refused too often. */
    boolean mayAsk()
    {
        return this.blocksLeft > 0 && this.refusalsLeft > 0;
    }

    /** Remembers the answer of the claim for one block and passes it on. */
    boolean countBlock(boolean allowed)
    {
        if (allowed)
        {
            this.blocksLeft--;
        } else
        {
            this.refusalsLeft--;
        }
        return allowed;
    }

    boolean canPay(double price)
    {
        if (price <= 0 || this.caster.capabilities.isCreativeMode || this.owed + price <= SoulNetworkHandler.getCurrentEssence(this.payer))
        {
            return true;
        }
        if (!this.poor)
        {
            this.poor = true;
            this.caster.addChatMessage(new ChatComponentTranslation("message.complexspell.outoflp"));
        }
        return false;
    }

    boolean charge(double price)
    {
        if (!this.canPay(price))
        {
            return false;
        }
        if (!this.caster.capabilities.isCreativeMode)
        {
            this.owed += Math.max(0, price);
        }
        return true;
    }

    /** Takes the owed LP from the network, a part of one LP waits for the next time. */
    void settle()
    {
        int lp = (int) this.owed;
        if (lp > 0)
        {
            this.owed -= lp;
            boolean begun = NetworkJournal.begin(NetworkJournal.COMPLEX_SPELL);
            SoulNetworkHandler.syphonFromNetwork(this.payer, lp);
            NetworkJournal.end(begun);
        }
    }
}
