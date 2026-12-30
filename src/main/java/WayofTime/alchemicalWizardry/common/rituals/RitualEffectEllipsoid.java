package WayofTime.alchemicalWizardry.common.rituals;

import java.util.ArrayList;
import java.util.List;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.api.rituals.IMasterRitualStone;
import WayofTime.alchemicalWizardry.api.rituals.RitualArea;
import WayofTime.alchemicalWizardry.api.rituals.RitualComponent;
import WayofTime.alchemicalWizardry.api.rituals.RitualEffect;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;

public class RitualEffectEllipsoid extends RitualEffect
{
    public static int maxRadius = 32;

    @Override
    public void performEffect(IMasterRitualStone ritualStone)
    {
        String owner = ritualStone.getOwner();

        int currentEssence = SoulNetworkHandler.getCurrentEssence(owner);
        World world = ritualStone.getWorld();
        int x = ritualStone.getXCoord();
        int y = ritualStone.getYCoord();
        int z = ritualStone.getZCoord();

        EntityPlayer player = RitualAccess.owner(ritualStone);
        IInventory sizes = RitualAccess.inventory(player, world, x, y + 1, z);

        if (sizes == null || sizes.getSizeInventory() < 3)
        {
            return;
        }

        int xSize = this.getRadius(sizes.getStackInSlot(0));
        int ySize = this.getRadius(sizes.getStackInSlot(1));
        int zSize = this.getRadius(sizes.getStackInSlot(2));

        int cost = 5;

        if (currentEssence < cost)
        {
            SoulNetworkHandler.causeNauseaToPlayer(owner);
            return;
        }

        IInventory inv = RitualAccess.inventory(player, world, x, y - 1, z);
        if (inv == null)
        {
            return;
        }

        ItemStack stack = null;
        int slot = 0;

        for (; slot < inv.getSizeInventory(); slot++)
        {
            stack = inv.getStackInSlot(slot);
            if (stack != null && stack.stackSize > 0 && stack.getItem() instanceof ItemBlock)
            {
                break;
            }
        }

        if (slot >= inv.getSizeInventory())
        {
            return;
        }

        Int3 lastPos = this.getLastPosition(ritualStone.getCustomRitualTag());

        int i = -xSize;
        int j = -ySize;
        int k = -zSize;

        if (lastPos != null)
        {
            i = Math.min(xSize, Math.max(-xSize, lastPos.xCoord));
            j = Math.min(ySize, Math.max(-ySize, lastPos.yCoord));
            k = Math.min(zSize + 1, Math.max(-zSize, lastPos.zCoord));

            if (lastPos.yCoord > ySize && world.getTotalWorldTime() % 20 != 0)
            {
                // finished, only the top layer is looked after
                return;
            }
        }

        // at most one block is placed and ten places are tried in a run, the walk goes on from the next place
        int count = 10;

        while (j <= ySize)
        {
            while (i <= xSize)
            {
                while (k <= zSize)
                {
                    if (y + j < 0 || y + j >= world.getHeight() || !this.isOnSurface(i, j, k, xSize, ySize, zSize))
                    {
                        k++;
                        continue;
                    }

                    if (count <= 0)
                    {
                        this.setLastPosition(ritualStone.getCustomRitualTag(), new Int3(i, j, k));
                        return;
                    }

                    count--;

                    int xPos = x + i;
                    int yPos = y + j;
                    int zPos = z + k;
                    k++;

                    if (!world.blockExists(xPos, yPos, zPos) || !world.getBlock(xPos, yPos, zPos).isAir(world, xPos, yPos, zPos))
                    {
                        continue;
                    }

                    // saved first: a block that fails to be placed must not be tried again after a restart
                    this.setLastPosition(ritualStone.getCustomRitualTag(), new Int3(i, j, k));

                    if (ClaimGuard.canPlace(player, world, xPos, yPos, zPos) && this.placeBlock(player, inv, slot, world, xPos, yPos, zPos))
                    {
                        SoulNetworkHandler.syphonFromNetwork(owner, cost);
                        count = 0;
                    }
                }
                k = -zSize;
                i++;
            }
            i = -xSize;
            j++;
            this.setLastPosition(ritualStone.getCustomRitualTag(), new Int3(i, j, k));
            return;
        }

        this.setLastPosition(ritualStone.getCustomRitualTag(), new Int3(-xSize, -ySize, -zSize));
    }

    private int getRadius(ItemStack stack)
    {
        return stack == null ? 0 : Math.min(maxRadius, stack.stackSize);
    }

    private boolean isOnSurface(int i, int j, int k, int xSize, int ySize, int zSize)
    {
        return !this.isInside(i, j, k, xSize - 0.50f, ySize - 0.50f, zSize - 0.50f) && this.isInside(i, j, k, xSize + 0.50f, ySize + 0.50f, zSize + 0.50f);
    }

    private boolean isInside(int i, int j, int k, float xSize, float ySize, float zSize)
    {
        return Math.pow(i * ySize * zSize, 2) + Math.pow(j * xSize * zSize, 2) + Math.pow(k * xSize * ySize, 2) <= Math.pow(xSize * ySize * zSize, 2);
    }

    /** Places one block of the slot the way its item does it, blocks of other mods expect a player there. */
    private boolean placeBlock(EntityPlayer player, IInventory inv, int slot, World world, int x, int y, int z)
    {
        ItemStack stack = inv.getStackInSlot(slot);
        ItemBlock item = (ItemBlock) stack.getItem();
        Block block = item.field_150939_a;

        ItemStack single = stack.copy();
        single.stackSize = 1;

        int meta = block.onBlockPlaced(world, x, y, z, 0, 0, 0, 0, item.getMetadata(stack.getItemDamage()));
        if (!item.placeBlockAt(single, player, world, x, y, z, 0, 0, 0, 0, meta))
        {
            return false;
        }

        world.playSoundEffect(x + 0.5F, y + 0.5F, z + 0.5F, block.stepSound.func_150496_b(), (block.stepSound.getVolume() + 1.0F) / 2.0F, block.stepSound.getPitch() * 0.8F);
        inv.decrStackSize(slot, 1);
        inv.markDirty();
        return true;
    }

    @Override
    public RitualArea getArea(IMasterRitualStone ritualStone)
    {
        IInventory sizes = RitualAccess.inventory(RitualAccess.owner(ritualStone), ritualStone.getWorld(), ritualStone.getXCoord(), ritualStone.getYCoord() + 1, ritualStone.getZCoord());
        if (sizes == null || sizes.getSizeInventory() < 3)
        {
            return null;
        }

        int xSize = this.getRadius(sizes.getStackInSlot(0));
        int ySize = this.getRadius(sizes.getStackInSlot(1));
        int zSize = this.getRadius(sizes.getStackInSlot(2));
        int x = ritualStone.getXCoord();
        int y = ritualStone.getYCoord();
        int z = ritualStone.getZCoord();
        return new RitualArea(x - xSize, y - ySize, z - zSize, x + xSize, y + ySize, z + zSize);
    }

    @Override
    public String getObstacle(IMasterRitualStone ritualStone)
    {
        return RitualAccess.lackOfChest(ritualStone);
    }

    @Override
    public int getCostPerRefresh()
    {
        return AlchemicalWizardry.ritualCostEllipsoid[1];
    }

    @Override
    public List<RitualComponent> getRitualComponentList()
    {
        ArrayList<RitualComponent> ellipsoidRitual = new ArrayList();

        ellipsoidRitual.add(new RitualComponent(-1, 0, -1, RitualComponent.DUSK));
        ellipsoidRitual.add(new RitualComponent(-1, 0, 1, RitualComponent.DUSK));
        ellipsoidRitual.add(new RitualComponent(1, 0, -1, RitualComponent.DUSK));
        ellipsoidRitual.add(new RitualComponent(1, 0, 1, RitualComponent.DUSK));

        ellipsoidRitual.add(new RitualComponent(4, 0, 0, RitualComponent.FIRE));
        ellipsoidRitual.add(new RitualComponent(5, 0, 0, RitualComponent.FIRE));
        ellipsoidRitual.add(new RitualComponent(5, 0, -1, RitualComponent.FIRE));
        ellipsoidRitual.add(new RitualComponent(5, 0, -2, RitualComponent.FIRE));
        ellipsoidRitual.add(new RitualComponent(-4, 0, 0, RitualComponent.FIRE));
        ellipsoidRitual.add(new RitualComponent(-5, 0, 0, RitualComponent.FIRE));
        ellipsoidRitual.add(new RitualComponent(-5, 0, 1, RitualComponent.FIRE));
        ellipsoidRitual.add(new RitualComponent(-5, 0, 2, RitualComponent.FIRE));

        ellipsoidRitual.add(new RitualComponent(0, 0, 4, RitualComponent.AIR));
        ellipsoidRitual.add(new RitualComponent(0, 0, 5, RitualComponent.AIR));
        ellipsoidRitual.add(new RitualComponent(1, 0, 5, RitualComponent.AIR));
        ellipsoidRitual.add(new RitualComponent(2, 0, 5, RitualComponent.AIR));
        ellipsoidRitual.add(new RitualComponent(0, 0, -4, RitualComponent.AIR));
        ellipsoidRitual.add(new RitualComponent(0, 0, -5, RitualComponent.AIR));
        ellipsoidRitual.add(new RitualComponent(-1, 0, -5, RitualComponent.AIR));
        ellipsoidRitual.add(new RitualComponent(-2, 0, -5, RitualComponent.AIR));

        ellipsoidRitual.add(new RitualComponent(3, 0, 1, RitualComponent.EARTH));
        ellipsoidRitual.add(new RitualComponent(3, 0, 2, RitualComponent.EARTH));
        ellipsoidRitual.add(new RitualComponent(3, 0, 3, RitualComponent.EARTH));
        ellipsoidRitual.add(new RitualComponent(2, 0, 3, RitualComponent.EARTH));
        ellipsoidRitual.add(new RitualComponent(-3, 0, -1, RitualComponent.EARTH));
        ellipsoidRitual.add(new RitualComponent(-3, 0, -2, RitualComponent.EARTH));
        ellipsoidRitual.add(new RitualComponent(-3, 0, -3, RitualComponent.EARTH));
        ellipsoidRitual.add(new RitualComponent(-2, 0, -3, RitualComponent.EARTH));

        ellipsoidRitual.add(new RitualComponent(1, 0, -3, RitualComponent.WATER));
        ellipsoidRitual.add(new RitualComponent(2, 0, -3, RitualComponent.WATER));
        ellipsoidRitual.add(new RitualComponent(3, 0, -3, RitualComponent.WATER));
        ellipsoidRitual.add(new RitualComponent(3, 0, -2, RitualComponent.WATER));
        ellipsoidRitual.add(new RitualComponent(-1, 0, 3, RitualComponent.WATER));
        ellipsoidRitual.add(new RitualComponent(-2, 0, 3, RitualComponent.WATER));
        ellipsoidRitual.add(new RitualComponent(-3, 0, 3, RitualComponent.WATER));
        ellipsoidRitual.add(new RitualComponent(-3, 0, 2, RitualComponent.WATER));

        return ellipsoidRitual;
    }
    
    public Int3 getLastPosition(NBTTagCompound tag)
    {
    	if(tag != null && tag.getBoolean("hasWorked"))
    	{
    		return Int3.readFromNBT(tag);
    	}
    	
    	return null;
    }
    
    public void setLastPosition(NBTTagCompound tag, Int3 pos)
    {
    	if(tag != null)
    	{
    		pos.writeToNBT(tag);
    		tag.setBoolean("hasWorked", true);
    	}
    }
}
