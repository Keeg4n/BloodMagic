package WayofTime.alchemicalWizardry.common.items;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.common.demonVillage.demonHoard.demon.IHoardDemon;

/** Whom the Dagger of Sacrifice takes and how much LP the altar gets for it. */
final class SacrificeValue
{
    private static final int USUAL = 500;
    private static final int USUAL_HEALTH = 20;

    private SacrificeValue()
    {
    }

    /** Some mods do not mark their bosses, so everything with too much health is spared as well. */
    static boolean canBeSacrificed(EntityLivingBase victim)
    {
        return !(victim instanceof IHoardDemon) && !(victim instanceof EntityPlayer) && !(victim instanceof IBossDisplayData) && !victim.isChild() && !victim.isDead && victim.getHealth() >= 0.5f
                && getNaturalHealth(victim) <= AlchemicalWizardry.sacrificeHealthLimit;
    }

    static int of(EntityLivingBase victim)
    {
        if (victim instanceof EntityVillager) return 2000;
        if (victim instanceof EntitySlime) return 150;
        if (victim instanceof EntityEnderman) return 200;
        if (victim instanceof EntityAnimal) return 250;
        if (!(victim instanceof IMob)) return USUAL;

        double bonus = Math.max(0, getNaturalHealth(victim) - USUAL_HEALTH) * AlchemicalWizardry.sacrificeLPPerHealth;
        return (int) Math.max(USUAL, Math.min(AlchemicalWizardry.sacrificeLPLimit, USUAL + bonus));
    }

    /** Without potions and other passing changes. */
    private static double getNaturalHealth(EntityLivingBase victim)
    {
        return victim.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue();
    }
}
