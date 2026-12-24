package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.ice;

import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.common.block.BlockSpellIce;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ProjectileDefaultIce extends ProjectileImpactEffect
{
    public ProjectileDefaultIce(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onEntityImpact(Entity mop, Entity proj)
    {

    }

    @Override
    public void onTileImpact(World world, MovingObjectPosition mop)
    {
        ForgeDirection side = ForgeDirection.getOrientation(mop.sideHit);
        SpellHelper.placeWithSpell(world, mop.blockX + side.offsetX, mop.blockY + side.offsetY, mop.blockZ + side.offsetZ, ModBlocks.blockSpellIce, BlockSpellIce.SHORT);
    }
}
