package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.LeftClickEffect;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;

public class ToolOffensiveWind extends LeftClickEffect
{
    private static final String LAST_HIT = "BM:HeavyHit";

    public ToolOffensiveWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public int onLeftClickEntity(ItemStack stack, EntityLivingBase attacked, EntityLivingBase weilder)
    {
        long now = attacked.worldObj.getTotalWorldTime();
        long last = attacked.getEntityData().getLong(LAST_HIT);

        //The same victim again only after twelve seconds
        if (last > 0 && now >= last && now - last < 240 || !(weilder instanceof EntityPlayer) || !SpellGuard.canAffect((EntityPlayer) weilder, attacked) || !SpellGuard.pay(stack, (EntityPlayer) weilder, (int) SpellLevels.price(100, this.costUpgrades)))
        {
            return 0;
        }
        attacked.getEntityData().setLong(LAST_HIT, now);
        attacked.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionHeavyHeart.id, 20 * SpellLevels.pick(this.powerUpgrades, 3, 4, 5, 6), this.potencyUpgrades));
        return 0;
    }
}
