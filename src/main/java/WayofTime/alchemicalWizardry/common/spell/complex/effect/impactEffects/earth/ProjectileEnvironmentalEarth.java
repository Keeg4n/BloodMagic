package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.EntitySpellProjectile;
import WayofTime.alchemicalWizardry.api.spell.ProjectileUpdateEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigm;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.TunnelShape;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ProjectileEnvironmentalEarth extends ProjectileUpdateEffect
{
    private static final int LENGTH = 8;
    private int nextLayer;
    private int silkDrops;

    public ProjectileEnvironmentalEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onUpdateEffect(Entity projectile)
    {
        if (!(projectile instanceof EntitySpellProjectile))
        {
            return;
        }

        EntitySpellProjectile drill = (EntitySpellProjectile) projectile;
        Vec3 dir = TunnelShape.straighten(drill.motionX, drill.motionY, drill.motionZ);
        double speed = Math.sqrt(drill.motionX * drill.motionX + drill.motionY * drill.motionY + drill.motionZ * drill.motionZ);
        drill.motionX = speed * dir.xCoord;
        drill.motionY = speed * dir.yCoord;
        drill.motionZ = speed * dir.zCoord;

        Vec3 start = drill.getStart();
        double flown = (drill.posX - start.xCoord) * dir.xCoord + (drill.posY - start.yCoord - 1) * dir.yCoord + (drill.posZ - start.zCoord) * dir.zCoord;
        TunnelShape tunnel = new TunnelShape(dir, SpellLevels.pick(this.powerUpgrades, 3, 5, 9, 12), SpellLevels.pick(this.powerUpgrades, 3, 3, 4, 5));
        double price = SpellLevels.price(5, this.costUpgrades);
        int x = MathHelper.floor_double(start.xCoord);
        int y = MathHelper.floor_double(start.yCoord + 0.01);
        int z = MathHelper.floor_double(start.zCoord);

        for (int layer = nextLayer; layer < LENGTH && layer <= flown + 2; layer++)
        {
            for (int[] at : tunnel.getLayer(layer))
            {
                this.digBlock(drill, drill.worldObj, x + at[0], y + at[1], z + at[2], price);
            }
            nextLayer = layer + 1;
        }
    }

    private void digBlock(EntitySpellProjectile drill, World world, int x, int y, int z, double price)
    {
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);

        if (world.isAirBlock(x, y, z) || SpellHelper.isBlockFluid(block) || block.getBlockHardness(world, x, y, z) < 0 || !SpellGuard.mayChange(world, x, y, z, price))
        {
            return;
        }

        boolean silk = drill.getIsSilkTouch() && silkDrops < 64 && block.canSilkHarvest(world, drill.shootingEntity, x, y, z, meta);
        List<ItemStack> kept = new ArrayList<ItemStack>();
        for (ItemStack stack : SpellHelper.getItemsFromBlock(world, block, x, y, z, meta, silk, 0))
        {
            if (!SpellParadigm.isFiltered(drill.getFilter(), stack))
            {
                kept.add(stack);
            }
        }

        if (silk)
        {
            silkDrops++;
        }
        if (world.setBlockToAir(x, y, z))
        {
            SpellGuard.keepDrops(kept);
        }
    }
}
