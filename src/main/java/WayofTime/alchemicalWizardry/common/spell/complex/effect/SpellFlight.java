package WayofTime.alchemicalWizardry.common.spell.complex.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.soulNetwork.NetworkJournal;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;

/**
 * Flight for LP: every second is paid from the network, the second cast ends it. The flight itself is the potion effect of the mod, given for
 * a short time and renewed, so it ends by itself if the server stops. Server side only.
 */
public final class SpellFlight
{
    public static final int ENDLESS = -1;
    private static final Map<UUID, SpellFlight> FLIGHTS = new HashMap<UUID, SpellFlight>();

    private final String payer;
    private final double price;
    private double owed;
    private int secondsLeft;
    private int ticks;

    private SpellFlight(String payer, int seconds, double price)
    {
        this.payer = payer;
        this.secondsLeft = seconds;
        this.price = price;
    }

    public static void toggle(EntityPlayer player, String payer, int seconds, double price)
    {
        if (FLIGHTS.containsKey(player.getUniqueID()))
        {
            stop(player);
            return;
        }

        FLIGHTS.put(player.getUniqueID(), new SpellFlight(payer, seconds, price));
        tick(player);
    }

    /** Every tick of the player. */
    public static void tick(EntityPlayer player)
    {
        SpellFlight flight = FLIGHTS.isEmpty() ? null : FLIGHTS.get(player.getUniqueID());

        if (flight == null || flight.ticks++ % 20 != 0)
        {
            return;
        }
        if (player.isDead || player.getHealth() <= 0 || flight.secondsLeft == 0 || !flight.pay(player))
        {
            stop(player);
            return;
        }
        if (flight.secondsLeft > 0)
        {
            flight.secondsLeft--;
        }
        player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionFlight.id, 30, 0, true));
    }

    private boolean pay(EntityPlayer player)
    {
        if (player.capabilities.isCreativeMode)
        {
            return true;
        }

        owed += price;
        int lp = (int) owed;
        owed -= lp;
        boolean begun = NetworkJournal.begin(NetworkJournal.COMPLEX_SPELL);
        boolean paid = lp <= 0 || SoulNetworkHandler.syphonFromNetwork(payer, lp) > 0;
        NetworkJournal.end(begun);
        if (paid)
        {
            return true;
        }
        player.addChatMessage(new ChatComponentTranslation("message.complexspell.outoflp"));
        return false;
    }

    /** Ends the flight, the player comes down softly. */
    public static void stop(EntityPlayer player)
    {
        if (FLIGHTS.remove(player.getUniqueID()) != null)
        {
            player.removePotionEffect(AlchemicalWizardry.customPotionFlight.id);
            player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionFeatherFall.id, 200, 0, true));
        }
    }
}
