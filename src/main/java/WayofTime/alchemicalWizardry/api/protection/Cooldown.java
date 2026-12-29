package WayofTime.alchemicalWizardry.api.protection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;

/** When a player may do something again, in ticks of the server. */
public final class Cooldown
{
    /** Between two complex spells. */
    public static final Cooldown SPELL = new Cooldown();
    /** Between two areas dug by the spell tool, only the hit block itself is dug before that. */
    public static final Cooldown AREA_DIG = new Cooldown();
    /** Between two cubes dug by a bound tool. */
    public static final Cooldown BOUND_TOOL = new Cooldown();

    /** The long pauses of the single effects, by the key of the effect. */
    private static final Map<String, Cooldown> EFFECTS = new HashMap<String, Cooldown>();

    private static final int MAX_PLAYERS = 1024;
    private final Map<UUID, Integer> readyAt = new HashMap<UUID, Integer>();

    private Cooldown()
    {
    }

    /** The pause of one effect: it does not hold the other spells of the player. */
    public static Cooldown ofEffect(String key)
    {
        Cooldown cooldown = EFFECTS.get(key);
        if (cooldown == null)
        {
            cooldown = new Cooldown();
            EFFECTS.put(key, cooldown);
        }
        return cooldown;
    }

    /** Ticks the player still has to wait. */
    public int left(EntityPlayer player)
    {
        Integer ready = this.readyAt.get(player.getUniqueID());
        return ready == null ? 0 : Math.max(0, ready - now());
    }

    /** The next time not earlier than after so many ticks. */
    public void start(EntityPlayer player, int ticks)
    {
        if (this.readyAt.size() > MAX_PLAYERS)
        {
            this.readyAt.clear();
        }
        this.readyAt.put(player.getUniqueID(), now() + ticks);
    }

    /** False while the player has to wait, otherwise the time starts again. */
    public boolean tryStart(EntityPlayer player, int ticks)
    {
        if (this.left(player) > 0)
        {
            return false;
        }
        this.start(player, ticks);
        return true;
    }

    private static int now()
    {
        return MinecraftServer.getServer().getTickCounter();
    }
}
