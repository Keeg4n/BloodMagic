package WayofTime.alchemicalWizardry.api.spell;

import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MathHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class MeleeSpellCenteredWorldEffect extends MeleeSpellWorldEffect
{
    protected float range;

    public MeleeSpellCenteredWorldEffect(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public void onWorldEffect(World world, EntityPlayer entityPlayer)
    {
        Vec3 lookVec = entityPlayer.getLook(1.0F).normalize();
        int x = MathHelper.floor_double(entityPlayer.posX + lookVec.xCoord * range);
        int y = MathHelper.floor_double(entityPlayer.posY + entityPlayer.getEyeHeight() + lookVec.yCoord * range);
        int z = MathHelper.floor_double(entityPlayer.posZ + lookVec.zCoord * range);

        //Not through walls: the first solid block on the way is the centre
        Vec3 eyes = Vec3.createVectorHelper(entityPlayer.posX, entityPlayer.posY + entityPlayer.getEyeHeight(), entityPlayer.posZ);
        MovingObjectPosition hit = world.rayTraceBlocks(eyes, eyes.addVector(lookVec.xCoord * range, lookVec.yCoord * range, lookVec.zCoord * range));

        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK)
        {
            x = hit.blockX;
            y = hit.blockY;
            z = hit.blockZ;
        }

        this.onCenteredWorldEffect(entityPlayer, world, x, y, z);
    }

    public void setRange(float range)
    {
        this.range = range;
    }

    public abstract void onCenteredWorldEffect(EntityPlayer player, World world, int posX, int posY, int posZ);
}
