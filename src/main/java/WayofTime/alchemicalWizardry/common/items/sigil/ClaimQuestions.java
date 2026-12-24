package WayofTime.alchemicalWizardry.common.items.sigil;

import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Asks the claim plugins on behalf of the sigils that go over many blocks all the time. The answers are kept for a while, a refusal for half
 * a minute, and the number of questions is limited per player, no matter how many sigils and armour upgrades work at once. Above the limit
 * the block counts as forbidden until the next second.
 */
public final class ClaimQuestions
{
    /** Harvest and Green Grove together */
    public static final ClaimQuestions PLANTS = new ClaimQuestions(20, 4, 200);
    public static final ClaimQuestions BRIDGE = new ClaimQuestions(60, 20, 40);
    /** Suppression and Ice Cloak */
    public static final ClaimQuestions LIQUIDS = new ClaimQuestions(100, 20, 40);

    /** Grass and flowers that bone meal spreads around the clicked block */
    public static final ClaimQuestions GRASS = new ClaimQuestions(100, 20, 200);
    /** Items pulled by Magnetism */
    public static final ClaimQuestions ITEMS = new ClaimQuestions(100, 20, 40);

    private static final int REFUSED_TICKS = 600;
    private static final int MAX_CELLS = 4096;

    private final int questionsPerSecond;
    private final int refusalsPerSecond;
    private final int allowedTicks;
    private final Map<String, Asked> players = new HashMap<String, Asked>();

    private ClaimQuestions(int questionsPerSecond, int refusalsPerSecond, int allowedTicks)
    {
        this.questionsPerSecond = questionsPerSecond;
        this.refusalsPerSecond = refusalsPerSecond;
        this.allowedTicks = allowedTicks;
    }

    public boolean mayTouch(EntityPlayer player, World world, int x, int y, int z)
    {
        if (world.isRemote)
        {
            return false;
        }

        int now = MinecraftServer.getServer().getTickCounter();
        Asked asked = getAsked(player.getCommandSenderName(), world.provider.dimensionId, now);

        long cell = (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
        Answer known = asked.cells.get(cell);
        if (known != null && now < known.until)
        {
            return known.allowed;
        }

        if (asked.questions >= questionsPerSecond || asked.refusals >= refusalsPerSecond)
        {
            return false;
        }

        boolean allowed = ClaimGuard.canTouch(player, world, x, y, z);
        asked.questions++;
        if (!allowed)
        {
            asked.refusals++;
        }

        if (asked.cells.size() >= MAX_CELLS)
        {
            asked.cells.clear();
        }
        asked.cells.put(cell, new Answer(allowed, now + (allowed ? allowedTicks : REFUSED_TICKS)));
        return allowed;
    }

    private Asked getAsked(String name, int dimension, int now)
    {
        Asked asked = players.get(name);
        if (asked == null)
        {
            //Forget the players who have left
            for (Iterator<Asked> it = players.values().iterator(); it.hasNext();)
            {
                if (now / 20 - it.next().second > 60)
                {
                    it.remove();
                }
            }
            asked = new Asked();
            players.put(name, asked);
        }

        if (asked.dimension != dimension || now / 20 < asked.second)
        {
            asked.cells.clear();
            asked.dimension = dimension;
        }

        if (asked.second != now / 20)
        {
            asked.second = now / 20;
            asked.questions = 0;
            asked.refusals = 0;
        }
        return asked;
    }

    private static class Asked
    {
        private final Map<Long, Answer> cells = new HashMap<Long, Answer>();
        private int dimension;
        private int second = -1;
        private int questions;
        private int refusals;
    }

    private static class Answer
    {
        private final boolean allowed;
        private final int until;

        private Answer(boolean allowed, int until)
        {
            this.allowed = allowed;
            this.until = until;
        }
    }
}
