package WayofTime.alchemicalWizardry.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.api.rituals.RitualArea;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws the edges of a ritual with green dust for ten seconds, and red columns where its owner may not build. */
@SideOnly(Side.CLIENT)
public class RitualAreaView
{
    private static final int SHOWN_TICKS = 200;
    private static final int BURST_PERIOD = 5;
    private static final int MAX_DOTS = 300;
    private static final int COLUMN_HEIGHT = 4;
    private static final float DUST_SIZE = 1.5F;

    private static RitualArea area;
    private static List<Int3> refused;
    private static World world;
    private static int ticksLeft;

    public static void show(RitualArea newArea, List<Int3> newRefused)
    {
        area = newArea;
        refused = newRefused;
        world = Minecraft.getMinecraft().theWorld;
        ticksLeft = SHOWN_TICKS;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || ticksLeft <= 0 || Minecraft.getMinecraft().isGamePaused())
        {
            return;
        }

        ticksLeft--;
        if (Minecraft.getMinecraft().theWorld != world)
        {
            ticksLeft = 0;
        }
        if (ticksLeft == 0)
        {
            world = null;
            return;
        }
        if (ticksLeft % BURST_PERIOD == 0)
        {
            drawEdges();
            drawRefused();
        }
    }

    private static void drawEdges()
    {
        double length = 4.0 * (area.sizeX() + area.sizeY() + area.sizeZ());
        double step = Math.max(0.5, length / MAX_DOTS);

        for (int side = 0; side < 4; side++)
        {
            boolean first = (side & 1) == 0;
            boolean second = (side & 2) == 0;
            double x = first ? area.minX : area.maxX + 1;
            double y = second ? area.minY : area.maxY + 1;
            for (double along = 0; along <= area.sizeX(); along += step)
            {
                dust(area.minX + along, y, first ? area.minZ : area.maxZ + 1, true);
            }
            for (double along = 0; along <= area.sizeZ(); along += step)
            {
                dust(x, y, area.minZ + along, true);
            }
            for (double along = 0; along <= area.sizeY(); along += step)
            {
                dust(x, area.minY + along, second ? area.minZ : area.maxZ + 1, true);
            }
        }
    }

    private static void drawRefused()
    {
        for (Int3 pos : refused)
        {
            for (double up = 0; up <= COLUMN_HEIGHT; up += 0.5)
            {
                dust(pos.xCoord + 0.5, pos.yCoord + up, pos.zCoord + 0.5, false);
            }
        }
    }

    /** Past the usual way: that one leaves out everything further than 16 blocks. */
    private static void dust(double x, double y, double z, boolean allowed)
    {
        Minecraft.getMinecraft().effectRenderer.addEffect(new EntityReddustFX(world, x, y, z, DUST_SIZE, allowed ? 0.2F : 1.0F, allowed ? 1.0F : 0.1F, allowed ? 0.3F : 0.1F));
    }
}
