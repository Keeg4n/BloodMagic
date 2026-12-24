package WayofTime.alchemicalWizardry.api.protection;

import java.util.List;

import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** Explosions and lightning which break nothing, light nothing and harm only whom their owner may harm. */
public final class HarmlessEffects
{
    private HarmlessEffects()
    {
    }

    /** Only the flash and the thunder. */
    public static void lightning(World world, double x, double y, double z)
    {
        if (world.isRemote)
        {
            return;
        }
        // the bolt lights fires in its constructor, above the world there is nothing to burn
        EntityLightningBolt bolt = new EntityLightningBolt(world, x, 1000, z);
        bolt.setPosition(x, y, z);
        MinecraftServer.getServer().getConfigurationManager().sendToAllNear(x, y, z, 512, world.provider.dimensionId, new S2CPacketSpawnGlobalEntity(bolt));
        world.playSoundEffect(x, y, z, "ambient.weather.thunder", 100.0F, 0.8F + world.rand.nextFloat() * 0.2F);
    }

    /**
     * Damage and knockback of a regular explosion of this size.
     *
     * @param owner  answers for the explosion, null - no player is hurt
     * @param source the entity that exploded, it is not hurt; null - the owner is the source of the damage
     */
    public static void explosion(World world, EntityPlayer owner, Entity source, double x, double y, double z, float size)
    {
        explosion(world, owner, source, x, y, z, size, Integer.MAX_VALUE);
    }

    /** @param playerDamage players get no more than this */
    public static void explosion(World world, EntityPlayer owner, Entity source, double x, double y, double z, float size, int playerDamage)
    {
        if (world.isRemote)
        {
            return;
        }
        world.playSoundEffect(x, y, z, "random.explode", 4.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);
        ((WorldServer) world).func_147487_a(size >= 2 ? "hugeexplosion" : "largeexplode", x, y, z, 1, 0, 0, 0, 0);

        float range = size * 2;
        DamageSource damage = DamageSource.setExplosionSource(new Explosion(world, source != null ? source : owner, x, y, z, size));
        Vec3 centre = Vec3.createVectorHelper(x, y, z);
        List<Entity> list = world.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x - range, y - range, z - range, x + range, y + range, z + range));
        for (Entity entity : list)
        {
            double distance = entity.getDistance(x, y, z) / range;
            if (entity == source || distance > 1 || !ClaimGuard.canHarm(owner, entity))
            {
                continue;
            }

            Vec3 push = Vec3.createVectorHelper(entity.posX - x, entity.posY + entity.getEyeHeight() - y, entity.posZ - z).normalize();
            double force = (1 - distance) * world.getBlockDensity(centre, entity.boundingBox);
            int amount = (int) ((force * force + force) / 2 * 8 * range + 1);
            entity.attackEntityFrom(damage, entity instanceof EntityPlayer ? Math.min(amount, playerDamage) : amount);
            double knockback = EnchantmentProtection.func_92092_a(entity, force);
            entity.addVelocity(push.xCoord * knockback, push.yCoord * knockback, push.zCoord * knockback);
            entity.velocityChanged = true;
        }
    }
}
