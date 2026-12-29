package WayofTime.alchemicalWizardry.common.spell.complex.effect;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;

/**
 * Walking on water with the Ice Cloak and on lava with the spell that replaced the lava pool. Runs on both sides: the client moves the
 * player, the server forgets the fall and shows the particles.
 */
public final class SurfaceWalk
{
    /** The level of Fire Resistance that also carries over lava. Potions give the first one, and the client knows the level already. */
    public static final int LAVA_LEVEL = 9;

    private static final double RISE_PER_TICK = 0.25;

    private SurfaceWalk()
    {
    }

    public static void update(EntityPlayer player)
    {
        PotionEffect cloak = player.getActivePotionEffect(AlchemicalWizardry.customPotionIceCloak);
        PotionEffect heat = player.getActivePotionEffect(Potion.fireResistance);

        if (cloak != null && stand(player, Material.water) && !player.worldObj.isRemote)
        {
            runOnIce(player, cloak.getAmplifier());
        }
        if (heat != null && heat.getAmplifier() == LAVA_LEVEL && stand(player, Material.lava) && !player.worldObj.isRemote && player.ticksExisted % 4 == 0)
        {
            showAtFeet(player, "flame", 3, 0.01);
        }
    }

    private static void runOnIce(EntityPlayer player, int level)
    {
        if (player.ticksExisted % 5 == 0)
        {
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 15, Math.min(3, level), true));
        }
        if (player.ticksExisted % 2 == 0)
        {
            showAtFeet(player, "blockcrack_79_0", 6, 0.02);
            showAtFeet(player, "snowshovel", 2, 0.01);
        }
    }

    private static void showAtFeet(EntityPlayer player, String particle, int count, double speed)
    {
        SpellHelper.showParticles(player.worldObj, particle, player.posX, player.boundingBox.minY + 0.05, player.posZ, count, 0.3, speed);
    }

    /** Keeps the player on the surface of this liquid. Sneaking lets them sink, jumping works as on the ground. */
    private static boolean stand(EntityPlayer player, Material liquid)
    {
        if (player.isSneaking() || player.capabilities.isFlying || player.ridingEntity != null)
        {
            return false;
        }

        double feet = player.boundingBox.minY;
        if (!player.worldObj.isRemote)
        {
            int top = MathHelper.floor_double(feet + 0.3);
            if (feet - top > 0.6 || !isSurface(player, top, liquid))
            {
                return false;
            }
        } else
        {
            if (climbOut(player, feet, liquid))
            {
                return true;
            }

            int top = findLanding(player, feet);
            if (player.motionY > 0 || feet + player.motionY > top || !isSurface(player, top, liquid))
            {
                return false;
            }
            player.motionY = top - feet;
            player.onGround = true;
        }
        player.fallDistance = 0;
        return true;
    }

    /** Lifts a player who stands in the liquid back to its surface if that is not deeper than two blocks. Client side only. */
    private static boolean climbOut(EntityPlayer player, double feet, Material liquid)
    {
        int bottom = MathHelper.floor_double(feet);
        int top = isSurface(player, bottom + 1, liquid) ? bottom + 1 : bottom + 2;
        if (feet - bottom < 0.001 && isSurface(player, bottom, liquid) || !isSurface(player, top, liquid))
        {
            return false;
        }
        if (!player.worldObj.getCollidingBoundingBoxes(player, player.boundingBox.getOffsetBoundingBox(0, top - feet, 0)).isEmpty())
        {
            //No room to stand there, for example under a bridge
            return false;
        }

        double rise = Math.min(RISE_PER_TICK, top - feet);
        player.moveEntity(0, rise, 0);
        player.motionY = 0;
        player.onGround = player.boundingBox.minY >= top - 0.001;
        player.fallDistance = 0;
        return true;
    }

    /** The first level under the feet that is not air. A falling player passes more than one block in a tick. */
    private static int findLanding(EntityPlayer player, double feet)
    {
        int x = MathHelper.floor_double(player.posX);
        int z = MathHelper.floor_double(player.posZ);
        int top = MathHelper.floor_double(feet + 0.3);
        int lowest = MathHelper.floor_double(feet + player.motionY);
        while (top > lowest && player.worldObj.isAirBlock(x, top - 1, z))
        {
            top--;
        }
        return top;
    }

    private static boolean isSurface(EntityPlayer player, int top, Material liquid)
    {
        World world = player.worldObj;
        int x = MathHelper.floor_double(player.posX);
        int z = MathHelper.floor_double(player.posZ);
        return world.getBlock(x, top - 1, z).getMaterial() == liquid && !world.getBlock(x, top, z).getMaterial().isLiquid();
    }
}
