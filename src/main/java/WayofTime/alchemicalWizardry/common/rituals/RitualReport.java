package WayofTime.alchemicalWizardry.common.rituals;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.api.rituals.RitualArea;
import WayofTime.alchemicalWizardry.api.rituals.RitualComponent;
import WayofTime.alchemicalWizardry.api.rituals.RitualEffect;
import WayofTime.alchemicalWizardry.api.rituals.Rituals;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.NewPacketHandler;
import WayofTime.alchemicalWizardry.common.SourceNames;
import WayofTime.alchemicalWizardry.common.tileEntity.TEMasterStone;

/** Tells the holder of the Sigil of Sight why a ritual does not work and shows how far it reaches. */
public final class RitualReport
{
    private static final String LAST_REPORT = "BMRitualReport";
    private static final int PAUSE = 40;
    /** The claim is asked at this many points along every side of the area. */
    private static final int POINTS = 5;

    private final EntityPlayer viewer;
    private final TEMasterStone stone;
    private final World world;

    private RitualReport(EntityPlayer viewer, TEMasterStone stone)
    {
        this.viewer = viewer;
        this.stone = stone;
        this.world = stone.getWorldObj();
    }

    /** Not more often than once in two seconds, the claim plugin is asked every time. */
    public static void show(EntityPlayer viewer, TEMasterStone stone)
    {
        long now = viewer.worldObj.getTotalWorldTime();
        long last = viewer.getEntityData().getLong(LAST_REPORT);
        if (last != 0 && now >= last && now - last < PAUSE)
        {
            return;
        }
        viewer.getEntityData().setLong(LAST_REPORT, now);

        RitualReport report = new RitualReport(viewer, stone);
        if (stone.isActive())
        {
            report.tellActive();
        } else
        {
            report.tellInactive();
        }
    }

    private void tellActive()
    {
        String ritual = this.stone.getCurrentRitual();
        RitualEffect effect = Rituals.ritualMap.get(ritual).effect;
        this.tell(EnumChatFormatting.GOLD, "message.ritualstate.name", SourceNames.ritual(ritual), this.stone.getOwner());

        boolean works = true;
        if (!this.stone.isRunning)
        {
            this.tell(EnumChatFormatting.RED, "message.ritualstate.redstone");
            works = false;
        }
        int cost = effect.getCostPerRefresh();
        if (SoulNetworkHandler.getCurrentEssence(this.stone.getOwner()) < cost)
        {
            this.tell(EnumChatFormatting.RED, "message.ritualstate.nolp", cost);
            works = false;
        }
        String obstacle = effect.getObstacle(this.stone);
        if (obstacle != null)
        {
            this.tell(EnumChatFormatting.RED, obstacle);
            works = false;
        }
        int pause = effect.getPause(this.stone);
        if (pause > 0)
        {
            this.tell(EnumChatFormatting.YELLOW, "message.ritualstate.pause", (pause + 19) / 20);
            works = false;
        }
        if (works)
        {
            this.tell(EnumChatFormatting.GREEN, "message.ritualstate.works");
        }

        this.showArea(effect.getArea(this.stone));
    }

    private void showArea(RitualArea area)
    {
        if (area == null)
        {
            this.tell(EnumChatFormatting.GRAY, "message.ritualstate.noarea");
            return;
        }

        this.tell(EnumChatFormatting.GRAY, "message.ritualstate.area", area.sizeX(), area.sizeY(), area.sizeZ());
        List<Int3> refused = this.findRefused(area);
        if (!refused.isEmpty())
        {
            this.tell(EnumChatFormatting.RED, "message.ritualstate.claim");
        }
        if (this.viewer instanceof EntityPlayerMP)
        {
            NewPacketHandler.INSTANCE.sendTo(NewPacketHandler.getRitualAreaPacket(area, refused), (EntityPlayerMP) this.viewer);
        }
    }

    /** The places on the level of the stone where the owner of the ritual may not build. Places that are not loaded are left out. */
    private List<Int3> findRefused(RitualArea area)
    {
        List<Int3> refused = new ArrayList<Int3>();
        EntityPlayer owner = RitualAccess.owner(this.stone);
        int y = Math.max(area.minY, Math.min(area.maxY, this.stone.yCoord));

        for (int i = 0; i < POINTS; i++)
        {
            for (int k = 0; k < POINTS; k++)
            {
                int x = area.minX + (area.maxX - area.minX) * i / (POINTS - 1);
                int z = area.minZ + (area.maxZ - area.minZ) * k / (POINTS - 1);
                if (this.world.blockExists(x, y, z) && !ClaimGuard.canTouch(owner, this.world, x, y, z))
                {
                    refused.add(new Int3(x, y, z));
                }
            }
        }
        return refused;
    }

    private void tellInactive()
    {
        String ready = Rituals.checkValidRitual(this.world, this.stone.xCoord, this.stone.yCoord, this.stone.zCoord);
        if (!ready.isEmpty())
        {
            Rituals ritual = Rituals.ritualMap.get(ready);
            this.tell(EnumChatFormatting.YELLOW, "message.ritualstate.ready", SourceNames.ritual(ready), ritual.crystalLevel, ritual.actCost);
            return;
        }

        Unfinished closest = this.findClosest();
        if (closest == null)
        {
            this.tell(EnumChatFormatting.RED, "message.ritualstate.unknown");
            return;
        }

        RitualComponent first = closest.wrong.get(0);
        this.tell(EnumChatFormatting.RED, closest.wasRunning ? "message.ritualstate.broken" : "message.ritualstate.unfinished", SourceNames.ritual(closest.ritual), closest.wrong.size());
        this.tell(EnumChatFormatting.RED, "message.ritualstate.stone", new ChatComponentTranslation("message.ritualstone." + first.getStoneType()), this.stone.xCoord + first.getX(closest.direction),
                this.stone.yCoord + first.getY(), this.stone.zCoord + first.getZ(closest.direction));
    }

    /** The ritual that was stopped here, otherwise the one with the fewest wrong stones, if at least half of it is built. */
    private Unfinished findClosest()
    {
        String broken = this.stone.getBrokenRitual();
        if (Rituals.ritualMap.containsKey(broken))
        {
            return new Unfinished(broken, this.stone.getDirection(), true);
        }

        Unfinished closest = null;
        for (String ritual : Rituals.ritualMap.keySet())
        {
            int size = Rituals.getRitualList(ritual).size();
            for (int direction = 1; direction <= 4; direction++)
            {
                Unfinished next = new Unfinished(ritual, direction, false);
                if (next.wrong.size() * 2 <= size && (closest == null || next.wrong.size() < closest.wrong.size()))
                {
                    closest = next;
                }
            }
        }
        return closest;
    }

    private void tell(EnumChatFormatting colour, String key, Object... values)
    {
        IChatComponent line = new ChatComponentTranslation(key, values);
        line.getChatStyle().setColor(colour);
        this.viewer.addChatMessage(line);
    }

    private final class Unfinished
    {
        private final String ritual;
        private final int direction;
        private final boolean wasRunning;
        private final List<RitualComponent> wrong;

        private Unfinished(String ritual, int direction, boolean wasRunning)
        {
            this.ritual = ritual;
            this.direction = direction;
            this.wasRunning = wasRunning;
            this.wrong = Rituals.getWrongStones(world, stone.xCoord, stone.yCoord, stone.zCoord, ritual, direction);
        }
    }
}
