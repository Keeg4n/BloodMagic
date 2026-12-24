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

    private SurfaceWalk()
    {
    }

    public static void update(EntityPlayer player)
    {
        PotionEffect cloak = player.getActivePotionEffect(AlchemicalWizardry.customPotionIceCloak);
        PotionEffect heat = player.getActivePotionEffect(Potion.fireResistance);

        if (cloak != null && stand(player, Material.water) && !player.worldObj.isRemote)
        {
            if (player.ticksExisted % 5 == 0)
            {
                player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 15, Math.min(3, cloak.getAmplifier()), true));
            }
            if (player.ticksExisted % 2 == 0)
            {
                SpellHelper.showParticles(player.worldObj, "blockcrack_79_0", player.posX, player.boundingBox.minY + 0.05, player.posZ, 6, 0.3, 0.02);
                SpellHelper.showParticles(player.worldObj, "snowshovel", player.posX, player.boundingBox.minY + 0.05, player.posZ, 2, 0.3, 0.01);
            }
        }

        if (heat != null && heat.getAmplifier() == LAVA_LEVEL && stand(player, Material.lava) && !player.worldObj.isRemote && player.ticksExisted % 4 == 0)
        {
            SpellHelper.showParticles(player.worldObj, "flame", player.posX, player.boundingBox.minY + 0.05, player.posZ, 3, 0.3, 0.01);
        }
    }

    /** Keeps the player on the surface of this liquid. Sneaking lets them sink, jumping works as on the ground. */
    private static boolean stand(EntityPlayer player, Material liquid)
    {
        if (player.isSneaking() || player.capabilities.isFlying || player.ridingEntity != null)
        {
            return false;
        }

        World world = player.worldObj;
        double feet = player.boundingBox.minY;
        int x = MathHelper.floor_double(player.posX);
        int z = MathHelper.floor_double(player.posZ);
        int top = MathHelper.floor_double(feet + 0.3);

        if (world.isRemote)
        {
            if (player.motionY > 0)
            {
                return false;
            }
            //The surface may be several blocks below, a falling player passes more than one in a tick
            int lowest = MathHelper.floor_double(feet + player.motionY);
            while (top > lowest && world.isAirBlock(x, top - 1, z))
            {
                top--;
            }
            if (feet + player.motionY > top)
            {
                return false;
            }
        }

        if (world.getBlock(x, top - 1, z).getMaterial() != liquid || world.getBlock(x, top, z).getMaterial().isLiquid() || !world.isRemote && feet - top > 0.6)
        {
            return false;
        }

        if (world.isRemote)
        {
            player.motionY = top - feet;
            player.onGround = true;
        }
        player.fallDistance = 0;
        return true;
    }
}
