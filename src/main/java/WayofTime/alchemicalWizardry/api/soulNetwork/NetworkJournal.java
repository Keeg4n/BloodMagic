package WayofTime.alchemicalWizardry.api.soulNetwork;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import WayofTime.alchemicalWizardry.api.items.interfaces.IBloodOrb;

/** Remembers for ten minutes what every network has paid for. It lives in memory only, a restart of the server empties it. */
public final class NetworkJournal
{
    public static final int MINUTES = 10;
    public static final String OTHER = "journal.source.other";
    public static final String ALCHEMY = "journal.source.alchemy";
    public static final String COMPLEX_SPELL = "journal.source.complexspell";

    private static final int TICKS_PER_MINUTE = 1200;
    private static final Map<String, Map<String, Account>> NETWORKS = new HashMap<String, Map<String, Account>>();
    private static String source;

    private NetworkJournal()
    {
    }

    /**
     * Names what the LP are taken for until {@link #end}. Inside of another source nothing changes: a sigil used by a ritual is the ritual.
     *
     * @param newSource a key of the language file
     * @return what to give to {@link #end}
     */
    public static boolean begin(String newSource)
    {
        if (source != null)
        {
            return false;
        }
        source = newSource;
        return true;
    }

    public static void end(boolean begun)
    {
        if (begun)
        {
            source = null;
        }
    }

    /** Blood orbs pay only for the machines they lie in. */
    public static String sourceOf(ItemStack stack)
    {
        return stack.getItem() instanceof IBloodOrb ? ALCHEMY : stack.getUnlocalizedName() + ".name";
    }

    static void record(String ownerName, int amount)
    {
        if (amount <= 0)
        {
            return;
        }

        Map<String, Account> network = NETWORKS.get(ownerName);
        if (network == null)
        {
            network = new HashMap<String, Account>();
            NETWORKS.put(ownerName, network);
        }

        String key = source == null ? OTHER : source;
        Account account = network.get(key);
        if (account == null)
        {
            account = new Account();
            network.put(key, account);
        }
        account.add(currentMinute(), amount);
    }

    /** What the network has paid for in the last ten minutes, the most expensive first. */
    public static List<Expense> expensesOf(String ownerName)
    {
        List<Expense> expenses = new ArrayList<Expense>();
        Map<String, Account> network = NETWORKS.get(ownerName);
        if (network == null)
        {
            return expenses;
        }

        for (Map.Entry<String, Account> entry : network.entrySet())
        {
            long lp = entry.getValue().total(currentMinute());
            if (lp > 0)
            {
                expenses.add(new Expense(entry.getKey(), lp));
            }
        }
        Collections.sort(expenses, new Comparator<Expense>()
        {
            @Override
            public int compare(Expense first, Expense second)
            {
                return first.lp == second.lp ? first.source.compareTo(second.source) : first.lp < second.lp ? 1 : -1;
            }
        });
        return expenses;
    }

    public static void clear()
    {
        NETWORKS.clear();
    }

    private static int currentMinute()
    {
        return MinecraftServer.getServer().getTickCounter() / TICKS_PER_MINUTE;
    }

    public static final class Expense
    {
        public final String source;
        public final long lp;

        private Expense(String source, long lp)
        {
            this.source = source;
            this.lp = lp;
        }
    }

    /** One sum for each of the last minutes, an old minute gives its place to the new one. */
    private static final class Account
    {
        private final long[] sums = new long[MINUTES];
        private final int[] minutes = new int[MINUTES];

        void add(int minute, int amount)
        {
            int place = minute % MINUTES;
            if (this.minutes[place] != minute)
            {
                this.minutes[place] = minute;
                this.sums[place] = 0;
            }
            this.sums[place] += amount;
        }

        long total(int now)
        {
            long total = 0;
            for (int i = 0; i < MINUTES; i++)
            {
                if (now - this.minutes[i] < MINUTES)
                {
                    total += this.sums[i];
                }
            }
            return total;
        }
    }
}
