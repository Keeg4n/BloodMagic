package WayofTime.alchemicalWizardry.common.spell.complex.effect;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.EntityLivingBase;

/** Mobs that may be hit more often than the game allows, for a short time. Server side only. */
public final class FrequentHits
{
    /** From this value of hurtResistantTime down the game accepts the next hit. */
    private static final int ACCEPTS_HIT = 10;
    private static final Map<EntityLivingBase, FrequentHits> VICTIMS = new WeakHashMap<EntityLivingBase, FrequentHits>();

    private final long until;
    private final int pause;

    private FrequentHits(long until, int pause)
    {
        this.until = until;
        this.pause = pause;
    }

    /** @param pause ticks between two hits, the game has 10 */
    public static void start(EntityLivingBase victim, int ticks, int pause)
    {
        VICTIMS.put(victim, new FrequentHits(victim.worldObj.getTotalWorldTime() + ticks, pause));
    }

    /** Every tick of the entity. */
    public static void tick(EntityLivingBase victim)
    {
        FrequentHits hits = VICTIMS.isEmpty() ? null : VICTIMS.get(victim);
        if (hits == null)
        {
            return;
        }
        if (victim.worldObj.getTotalWorldTime() > hits.until || victim.isDead)
        {
            VICTIMS.remove(victim);
        } else if (victim.hurtResistantTime > ACCEPTS_HIT && victim.hurtResistantTime <= victim.maxHurtResistantTime - hits.pause + 1)
        {
            victim.hurtResistantTime = ACCEPTS_HIT;
        }
    }
}
