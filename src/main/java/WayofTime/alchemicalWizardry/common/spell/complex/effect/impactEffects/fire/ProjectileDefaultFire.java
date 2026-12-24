package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.fire;

import WayofTime.alchemicalWizardry.api.spell.ProjectileImpactEffect;
import WayofTime.alchemicalWizardry.common.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ProjectileDefaultFire extends ProjectileImpactEffect
{
    public ProjectileDefaultFire(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onEntityImpact(Entity mop, Entity proj)
    {
        Vec3 blockVec = SpellHelper.getEntityBlockVector(mop);

        int x = (int) (blockVec.xCoord);
        int y = (int) (blockVec.yCoord);
        int z = (int) (blockVec.zCoord);
        World world = mop.worldObj;

        if (Blocks.fire.canPlaceBlockAt(world, x, y, z) && world.isAirBlock(x, y, z) && SpellGuard.mayChange(world, x, y, z))
        {
            world.setBlock(x, y, z, Blocks.fire);
        }
    }

    @Override
    public void onTileImpact(World world, MovingObjectPosition mop)
    {
        ForgeDirection sideHit = ForgeDirection.getOrientation(mop.sideHit);

        int x = mop.blockX + sideHit.offsetX;
        int y = mop.blockY + sideHit.offsetY;
        int z = mop.blockZ + sideHit.offsetZ;

        if (Blocks.fire.canPlaceBlockAt(world, x, y, z) && world.isAirBlock(x, y, z) && SpellGuard.mayChange(world, x, y, z))
        {
            world.setBlock(x, y, z, Blocks.fire);
        }
    }
}
