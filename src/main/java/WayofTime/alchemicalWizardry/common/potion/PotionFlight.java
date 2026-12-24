package WayofTime.alchemicalWizardry.common.potion;

import WayofTime.alchemicalWizardry.common.omega.OmegaFlight;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellFlight;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;

public class PotionFlight extends Potion
{
    private static final String FLIGHT_BEFORE = "BM:FlightBefore";

    public PotionFlight(int par1, boolean par2, int par3)
    {
        super(par1, par2, par3);
    }

    @Override
    public Potion setIconIndex(int par1, int par2)
    {
        super.setIconIndex(par1, par2);
        return this;
    }

    /**
     * Gives and takes the flight, every tick on both sides. What the player could do before is remembered in their data, so the end of the
     * effect takes away only its own flight and not the one given by a plugin, also after a restart.
     */
    public static void update(EntityPlayer player)
    {
        boolean active = player.isPotionActive(AlchemicalWizardry.customPotionFlight);
        boolean started = player.getEntityData().hasKey(FLIGHT_BEFORE);

        if (active && !started)
        {
            player.getEntityData().setBoolean(FLIGHT_BEFORE, player.capabilities.allowFlying);
            setFlight(player, true);
        } else if (active && !player.worldObj.isRemote && !player.capabilities.allowFlying)
        {
            //Somebody else has switched it off, so it stays off
            player.getEntityData().removeTag(FLIGHT_BEFORE);
            player.removePotionEffect(AlchemicalWizardry.customPotionFlight.id);
            SpellFlight.stop(player);
            OmegaFlight.refuse(player);
        } else if (!active && started)
        {
            boolean before = player.getEntityData().getBoolean(FLIGHT_BEFORE);
            player.getEntityData().removeTag(FLIGHT_BEFORE);
            if (!before && !player.capabilities.isCreativeMode)
            {
                setFlight(player, false);
            }
        }
    }

    /** The game itself takes the flight away when a player joins. That is not a refusal, so the effect may give it again. */
    public static void onJoin(EntityPlayer player)
    {
        if (!player.capabilities.allowFlying)
        {
            player.getEntityData().removeTag(FLIGHT_BEFORE);
        }
    }

    private static void setFlight(EntityPlayer player, boolean allowed)
    {
        player.capabilities.allowFlying = allowed;
        player.capabilities.isFlying &= allowed;
        if (!player.worldObj.isRemote)
        {
            player.sendPlayerAbilities();
        }
    }
}
