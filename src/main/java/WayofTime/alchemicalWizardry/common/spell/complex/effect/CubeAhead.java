package WayofTime.alchemicalWizardry.common.spell.complex.effect;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.util.ForgeDirection;

/** The cube that is dug into a wall the player looks at: it starts at the hit side and goes inwards. */
public final class CubeAhead
{
    public final int x;
    public final int y;
    public final int z;
    private final ForgeDirection side;
    private final int radius;

    public CubeAhead(EntityPlayer player, MovingObjectPosition target, int radius)
    {
        this.side = ForgeDirection.getOrientation(target.sideHit);
        this.radius = radius;
        this.x = target.blockX - side.offsetX * radius;
        this.z = target.blockZ - side.offsetZ * radius;

        //Digging forwards the floor stays whole: the cube stands on the level of the feet
        int feet = MathHelper.floor_double(player.boundingBox.minY + 0.01);
        int centre = target.blockY - side.offsetY * radius;
        this.y = side.offsetY == 0 && target.blockY >= feet ? Math.max(centre, feet + radius) : centre;
    }

    /** How many blocks behind the hit side this offset from the centre is, 0 is the side itself. */
    public int getDepth(int[] at)
    {
        return this.radius - at[0] * this.side.offsetX - at[1] * this.side.offsetY - at[2] * this.side.offsetZ;
    }
}
