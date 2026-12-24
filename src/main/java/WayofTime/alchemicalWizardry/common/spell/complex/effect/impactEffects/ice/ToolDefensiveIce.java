package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.SummonToolEffect;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ToolDefensiveIce extends SummonToolEffect
{
    public ToolDefensiveIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public int onSummonTool(ItemStack toolStack, World world, Entity entity)
    {
        int horizRadius = this.powerUpgrades * 2 + 2;
        int vertRadius = this.powerUpgrades * 3 + 2;

        List<Entity> entities = SpellHelper.getEntitiesInRange(world, entity.posX, entity.posY, entity.posZ, horizRadius, vertRadius);
        for (Entity target : entities)
        {
            if (target instanceof EntityLiving && SpellGuard.mayAffect(target))
            {
                ((EntityLiving) target).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 1));
            }
        }
        return 0;
    }
}
