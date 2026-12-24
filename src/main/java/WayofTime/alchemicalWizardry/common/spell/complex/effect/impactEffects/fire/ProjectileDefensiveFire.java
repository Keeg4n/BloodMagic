package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ProjectileDefensiveFire extends ProjectileImpactEffect
{
    public ProjectileDefensiveFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onEntityImpact(Entity mop, Entity proj)
    {
        mop.setFire(2 * (this.potencyUpgrades + 1));
    }

    @Override
    public void onTileImpact(World world, MovingObjectPosition mop)
    {
        double price = SpellLevels.price(125, this.costUpgrades);
        for (int[] at : SpellArea.bigCube(this.powerUpgrades))
        {
            if (!world.isAirBlock(mop.blockX + at[0], mop.blockY + at[1], mop.blockZ + at[2]))
            {
                SpellHelper.smeltBlockInWorld(world, mop.blockX + at[0], mop.blockY + at[1], mop.blockZ + at[2], price);
            }
        }
    }
}
