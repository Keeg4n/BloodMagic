package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.wind;

import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.LeftClickEffect;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;

public class ToolDefensiveWind extends LeftClickEffect
{
    public ToolDefensiveWind(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public int onLeftClickEntity(ItemStack stack, EntityLivingBase attacked, EntityLivingBase weilder)
    {
        Vec3 vec = weilder.getLookVec();
        vec.yCoord = 0;
        vec = vec.normalize();
        double velocity = SpellLevels.pick(this.powerUpgrades, 0.5, 0.67, 0.83, 1);

        attacked.motionX += vec.xCoord * velocity;
        attacked.motionY += SpellLevels.pick(this.potencyUpgrades, 0.1, 0.23, 0.37, 0.5);
        attacked.motionZ += vec.zCoord * velocity;
        return 0;
    }
}
