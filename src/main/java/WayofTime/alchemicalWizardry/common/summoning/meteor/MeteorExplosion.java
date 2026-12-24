package WayofTime.alchemicalWizardry.common.summoning.meteor;

import java.util.Iterator;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.world.ExplosionEvent;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** An explosion the owner of the meteor answers for: it spares the blocks and the creatures that the owner may not touch. */
public class MeteorExplosion extends Explosion
{
    static
    {
        MinecraftForge.EVENT_BUS.register(new EntityFilter());
    }

    private final World world;
    private final EntityPlayer owner;

    public MeteorExplosion(World world, Entity meteor, EntityPlayer owner, double x, double y, double z, float size, boolean destroyBlocks)
    {
        super(world, meteor, x, y, z, size);
        this.world = world;
        this.owner = owner;
        this.isSmoking = destroyBlocks;
    }

    @Override
    public EntityLivingBase getExplosivePlacedBy()
    {
        return this.owner;
    }

    /** The same steps as in WorldServer.newExplosion, with the claims asked before the blocks are destroyed. */
    public void explode()
    {
        if (ForgeEventFactory.onExplosionStart(this.world, this))
        {
            return;
        }

        this.doExplosionA();

        if (this.isSmoking)
        {
            Iterator iterator = this.affectedBlockPositions.iterator();
            while (iterator.hasNext())
            {
                ChunkPosition pos = (ChunkPosition) iterator.next();
                if (this.world.isAirBlock(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ) || !ClaimGuard.canBreak(this.owner, this.world, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ))
                {
                    iterator.remove();
                }
            }
        }

        this.doExplosionB(false);

        if (!this.isSmoking)
        {
            this.affectedBlockPositions.clear();
        }

        for (Object found : this.world.playerEntities)
        {
            EntityPlayer player = (EntityPlayer) found;
            if (player instanceof EntityPlayerMP && player.getDistanceSq(this.explosionX, this.explosionY, this.explosionZ) < 4096.0D)
            {
                ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(new S27PacketExplosion(this.explosionX, this.explosionY, this.explosionZ, this.explosionSize, this.affectedBlockPositions, (Vec3) this.func_77277_b().get(player)));
            }
        }
    }

    public static class EntityFilter
    {
        @SubscribeEvent
        public void onDetonate(ExplosionEvent.Detonate event)
        {
            if (!(event.explosion instanceof MeteorExplosion))
            {
                return;
            }

            Iterator<Entity> iterator = event.getAffectedEntities().iterator();
            while (iterator.hasNext())
            {
                if (!ClaimGuard.canHarm(((MeteorExplosion) event.explosion).owner, iterator.next()))
                {
                    iterator.remove();
                }
            }
        }
    }
}
