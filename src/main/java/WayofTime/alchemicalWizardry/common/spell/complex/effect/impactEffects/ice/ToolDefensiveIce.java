package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.SummonToolEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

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
        List<Entity> entityList = SpellHelper.getEntitiesInRange(world, entity.posX, entity.posY, entity.posZ, horizRadius, vertRadius);

        for (Entity ent : entityList)
        {
            if (ent instanceof EntityLivingBase && !ent.equals(entity) && SpellGuard.mayAffect(ent))
            {
                ((EntityLivingBase) ent).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, this.potencyUpgrades * 2));
            }
        }

        Vec3 blockVec = SpellHelper.getEntityBlockVector(entity);

        int x = (int) (blockVec.xCoord);
        int y = (int) (blockVec.yCoord);
        int z = (int) (blockVec.zCoord);

        for (int[] at : SpellGuard.nearestFirst(horizRadius, -vertRadius, vertRadius))
        {
            int posX = x + at[0];
            int posY = y + at[1];
            int posZ = z + at[2];

            SpellHelper.freezeWaterWithSpell(world, posX, posY, posZ);
            if (world.isSideSolid(posX, posY, posZ, ForgeDirection.UP) && world.isAirBlock(posX, posY + 1, posZ) && SpellGuard.mayChange(world, posX, posY + 1, posZ))
            {
                world.setBlock(posX, posY + 1, posZ, Blocks.snow_layer);
            }
        }

        return 0;
    }
}
