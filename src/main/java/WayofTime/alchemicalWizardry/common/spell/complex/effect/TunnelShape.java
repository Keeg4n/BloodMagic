package WayofTime.alchemicalWizardry.common.spell.complex.effect;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Vec3;
import WayofTime.alchemicalWizardry.api.spell.SpellArea;

/** Which blocks a tunnel in any direction takes. The offsets are counted from the block where the feet of the digger are. */
public final class TunnelShape
{
    /** A look that is nearly level or nearly along an axis digs exactly so: the floor and the walls stay even. */
    private static final double SNAP_PITCH = 15;
    private static final double SNAP_YAW = 8;
    private static final double VERTICAL_PITCH = 75;
    /** The steps are counted from the head: a tunnel downwards starts with the block before the eyes. */
    private static final int HEAD = 1;

    private final Vec3 forward;
    private final Vec3 right;
    private final Vec3 up;
    private final int left;
    private final int width;
    private final int bottom;
    private final int height;
    private final int firstStep;

    /** @param forward a direction made by {@link #straighten} */
    public TunnelShape(Vec3 forward, int width, int height)
    {
        boolean vertical = Math.abs(forward.yCoord) > 0.999;
        double flat = Math.sqrt(forward.xCoord * forward.xCoord + forward.zCoord * forward.zCoord);
        this.forward = forward;
        this.right = vertical ? vec(1, 0, 0) : vec(Math.abs(forward.zCoord) < 1e-6 ? 0 : forward.zCoord / flat, 0, Math.abs(forward.xCoord) < 1e-6 ? 0 : -forward.xCoord / flat);
        this.up = vertical ? vec(0, 0, 1) : vec(-forward.xCoord * forward.yCoord / flat, flat, -forward.zCoord * forward.yCoord / flat);
        this.width = width;
        this.left = -(width - 1) / 2;
        this.height = height;
        this.bottom = vertical ? -(height - 1) / 2 : 0;
        //Straight down the first block under the head is the digger
        this.firstStep = vertical && forward.yCoord < 0 ? 2 : 1;
    }

    /** The direction of this motion, turned to the level or to the axis if it is close to it. */
    public static Vec3 straighten(double x, double y, double z)
    {
        double flat = Math.sqrt(x * x + z * z);
        double pitch = Math.toDegrees(Math.atan2(y, flat));
        if (Math.abs(pitch) > VERTICAL_PITCH)
        {
            return vec(0, pitch > 0 ? 1 : -1, 0);
        }
        double yaw = Math.toDegrees(Math.atan2(x, z));
        double axis = Math.round(yaw / 90) * 90;
        yaw = Math.toRadians(Math.abs(yaw - axis) < SNAP_YAW ? axis : yaw);
        pitch = Math.toRadians(Math.abs(pitch) < SNAP_PITCH ? 0 : pitch);
        return vec(Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
    }

    /** The blocks of one step of the tunnel, the nearest to its middle line first. */
    public List<int[]> getLayer(int layer)
    {
        List<int[]> blocks = new ArrayList<int[]>();
        int step = layer + this.firstStep;
        int reach = Math.max(this.width, this.height) + 1;
        int x = (int) Math.round(this.forward.xCoord * step);
        int y = HEAD + (int) Math.round(this.forward.yCoord * step);
        int z = (int) Math.round(this.forward.zCoord * step);

        for (int[] at : SpellArea.nearestFirst(x - reach, x + reach, y - reach, y + reach, z - reach, z + reach))
        {
            if (round(new int[] {at[0], at[1] - HEAD, at[2]}, this.forward) == step && isWithin(round(at, this.right), this.left, this.width) && isWithin(round(at, this.up), this.bottom, this.height))
            {
                blocks.add(at);
            }
        }
        return blocks;
    }

    private static boolean isWithin(long value, int first, int count)
    {
        return value >= first && value < first + count;
    }

    private static long round(int[] at, Vec3 axis)
    {
        return Math.round(at[0] * axis.xCoord + at[1] * axis.yCoord + at[2] * axis.zCoord);
    }

    private static Vec3 vec(double x, double y, double z)
    {
        return Vec3.createVectorHelper(x, y, z);
    }
}
