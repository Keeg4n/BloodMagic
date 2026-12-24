package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.LeftClickEffect;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class ToolDefaultIce extends LeftClickEffect
{
    public ToolDefaultIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public int onLeftClickEntity(ItemStack stack, EntityLivingBase attacked, EntityLivingBase weilder)
    {
        attacked.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20 * SpellLevels.pick(this.powerUpgrades, 2, 3, 3, 4), SpellLevels.pick(this.powerUpgrades, 0, 0, 1, 1)));
        return 0;
    }
}
