package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.spell.EntitySpellProjectile;
import WayofTime.alchemicalWizardry.api.spell.ProjectileUpdateEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigm;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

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
        ForgeDirection dir = this.straighten(drill);
        Vec3 start = drill.getStart();
        double flown = (drill.posX - start.xCoord) * dir.offsetX + (drill.posY - start.yCoord) * dir.offsetY + (drill.posZ - start.zCoord) * dir.offsetZ;

        for (int layer = nextLayer; layer < LENGTH && layer <= flown + 2; layer++)
        {
            this.digLayer(drill, start, dir, layer);
            nextLayer = layer + 1;
        }
    }

    /** The tunnel goes along one axis, so the drill flies along it too. */
    private ForgeDirection straighten(EntitySpellProjectile drill)
    {
        double x = Math.abs(drill.motionX);
        double y = Math.abs(drill.motionY);
        double z = Math.abs(drill.motionZ);
        double speed = Math.sqrt(x * x + y * y + z * z);
        ForgeDirection dir;

        if (y > x && y > z)
        {
            dir = drill.motionY > 0 ? ForgeDirection.UP : ForgeDirection.DOWN;
        }
        else if (x > z)
        {
            dir = drill.motionX > 0 ? ForgeDirection.EAST : ForgeDirection.WEST;
        }
        else
        {
            dir = drill.motionZ > 0 ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
        }

        drill.motionX = speed * dir.offsetX;
        drill.motionY = speed * dir.offsetY;
        drill.motionZ = speed * dir.offsetZ;
        return dir;
    }

    private void digLayer(EntitySpellProjectile drill, Vec3 start, ForgeDirection dir, int layer)
    {
        World world = drill.worldObj;
        int width = SpellLevels.pick(this.powerUpgrades, 3, 5, 9, 12);
        int height = SpellLevels.pick(this.powerUpgrades, 3, 3, 4, 5);
        double price = SpellLevels.price(5, this.costUpgrades);
        int x = MathHelper.floor_double(start.xCoord);
        int y = MathHelper.floor_double(start.yCoord + 0.01);
        int z = MathHelper.floor_double(start.zCoord);
        int left = -(width - 1) / 2;
        int right = width / 2;
        int bottom = 0;

        if (dir.offsetY != 0)
        {
            y += dir.offsetY > 0 ? 2 + layer : -1 - layer;
            bottom = -(height - 1) / 2;
        }
        else
        {
            x += dir.offsetX * (layer + 1);
            z += dir.offsetZ * (layer + 1);
        }

        //Two sides of the layer: a is the width, b is the height
        for (int[] at : SpellArea.nearestFirst(left, right, bottom, bottom + height - 1, 0, 0))
        {
            int a = at[0];
            int b = at[1];
            if (dir.offsetY != 0)
            {
                this.digBlock(drill, world, x + a, y, z + b, price);
            }
            else
            {
                this.digBlock(drill, world, x + a * Math.abs(dir.offsetZ), y + b, z + a * Math.abs(dir.offsetX), price);
            }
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
