package WayofTime.alchemicalWizardry.common.demonVillage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.common.demonVillage.tileEntity.IRoadWard;
import WayofTime.alchemicalWizardry.common.demonVillage.tileEntity.TEDemonPortal;

public class DemonVillagePath
{
    public int xPos;
    public int yPos;
    public int zPos;
    public ForgeDirection dir;
    public int length;
    
    public static boolean canGoDown = true;
    public static boolean tunnelIfObstructed = false;
    public static boolean createBridgeInAirIfObstructed = false;

    public DemonVillagePath(int xi, int yi, int zi, ForgeDirection dir, int length)
    {
        this.xPos = xi;
        this.yPos = yi;
        this.zPos = zi;
        this.dir = dir;
        this.length = length;
    }

    /**
     * The whole road is planned first and laid only if every block of it is allowed.
     */
    public Int3AndBool constructFullPath(TEDemonPortal portal, World world, int clearance)
    {
        int xi = this.xPos;
        int yi = this.yPos;
        int zi = this.zPos;
        int rad = this.getRoadRadius();
        int value = 0;

        List<Int3> road = new ArrayList<Int3>();
        List<Int3> tunnel = new ArrayList<Int3>();

        int finalYPos = this.constructPartialPath(world, clearance, xi - rad * dir.offsetX, yi, zi - rad * dir.offsetZ, dir, length + rad, null, null);

        for (int i = -rad; i <= rad; i++)
        {
            value = Math.max(this.constructPartialPath(world, clearance, xi - rad * dir.offsetX + i * dir.offsetZ, yi, zi - rad * dir.offsetZ + i * dir.offsetX, dir, length + 2 * rad, road, tunnel), value);
            if(TEDemonPortal.printDebug)
            System.out.println("" + (length + 2 * rad) + ", " + value + "");
        }

        Int3 position = new Int3(xi, finalYPos, zi);

        if (!portal.canChangeAll(road) || !portal.canChangeAll(tunnel))
        {
            Int3AndBool refused = new Int3AndBool(position, false);
            refused.refused = true;
            return refused;
        }

        for (Int3 pos : road)
        {
            portal.setVillageBlock(pos.xCoord, pos.yCoord, pos.zCoord, portal.getRoadBlock(), portal.getRoadMeta());
        }

        for (Int3 pos : tunnel)
        {
            portal.setVillageBlock(pos.xCoord, pos.yCoord, pos.zCoord, Blocks.air, 0);
        }

        boolean bool = value >= length + 2 * rad;

        return new Int3AndBool(position, bool);
    }

    /** The chunks the road looks at, with the neighbours which are told about the changed blocks. */
    public boolean isLoaded(World world)
    {
        int reach = length + 2 * this.getRoadRadius() + 1;
        int side = this.getRoadRadius() + 1;
        int x2 = xPos + dir.offsetX * reach;
        int z2 = zPos + dir.offsetZ * reach;

        return world.checkChunksExist(Math.min(xPos, x2) - side, 0, Math.min(zPos, z2) - side, Math.max(xPos, x2) + side, 0, Math.max(zPos, z2) + side);
    }

    public class Int3AndBool
    {
    	public Int3 coords;
    	public boolean bool;
    	public boolean refused; // a claim, a tile entity or an unbreakable block is in the way
    	public Int3AndBool(Int3 int3, boolean bool)
    	{
    		this.coords = int3;
    		this.bool = bool;
    	}
    }

    /**
     *
     * @param world
     * @param clearance
     * @param xi
     * @param yi
     * @param zi
     * @param dir
     * @param length
     * @param road          the blocks to turn into the road are added here, null - only look for the final height
     * @param tunnel        the blocks to dig out above the road
     * @return				length if a road is planned, yi if not
     */
    public int constructPartialPath(World world, int clearance, int xi, int yi, int zi, ForgeDirection dir, int length, List<Int3> road, List<Int3> tunnel)
    {
        boolean doConstruct = road != null;

        for (int i = 0; i < length; i++)
        {
            int x = xi + i * dir.offsetX;
            int z = zi + i * dir.offsetZ;

            boolean completed = false;

            for (int yOffset = 0; yOffset <= clearance; yOffset++)
            {
                if (this.isRoadGround(world, x, yi + yOffset, z))
                {
                    yi += yOffset;
                    completed = true;
                } else if (canGoDown && this.isRoadGround(world, x, yi - yOffset, z))
                {
                    yi -= yOffset;
                    completed = true;
                }

                if (completed)
                {
                    if (doConstruct)
                    {
                        road.add(new Int3(x, yi, z));
                    }
                    break;
                }
            }

            if(!completed)
            {
            	boolean returnAmount = true;
            	Block block1 = world.getBlock(x, yi, z);
            	if(createBridgeInAirIfObstructed)
            	{
                    if (block1.isReplaceable(world, x, yi, z) || !this.isBlockReplaceable(block1) || !this.forceReplaceBlock(block1))
                    {
                		returnAmount = false;

                    	if(doConstruct)
                        {
                    		road.add(new Int3(x, yi, z));
                        }
                    }
            	}else if(tunnelIfObstructed)
            	{
            		if (!block1.isReplaceable(world, x, yi, z) || this.isBlockReplaceable(block1) || !this.forceReplaceBlock(block1))
                    {
                		returnAmount = false;

                    	if(doConstruct)
                        {
                    		road.add(new Int3(x, yi, z));
                    		tunnel.add(new Int3(x, yi + 1, z));
                    		tunnel.add(new Int3(x, yi + 2, z));
                    		tunnel.add(new Int3(x, yi + 3, z));
                        }
                    }
            	}

            	if(returnAmount)
        		{
                	return doConstruct ? i : yi;
        		}
            }
        }

        return doConstruct ? length : yi;
    }

    /** Ground with free space above it, or a liquid: the road goes here. */
    private boolean isRoadGround(World world, int x, int y, int z)
    {
        Block block = world.getBlock(x, y, z);
        Block highBlock = world.getBlock(x, y + 1, z);

        return this.forceReplaceBlock(block) || !block.isReplaceable(world, x, y, z) && this.isBlockReplaceable(block) && (this.forceCanTunnelUnder(highBlock) || highBlock.isReplaceable(world, x, y + 1, z));
    }

    public int getRoadRadius()
    {
        return 1;
    }

    public boolean isBlockReplaceable(Block block)
    {
        return !(block.getMaterial() == Material.leaves || block.getMaterial() == Material.vine || block instanceof IRoadWard) &&!block.equals(ModBlocks.blockDemonPortal);
    }
    
    public boolean forceReplaceBlock(Block block)
    {
    	return block.getMaterial().isLiquid();
    }
    
    public boolean forceCanTunnelUnder(Block block)
    {
    	return block instanceof BlockFlower || block == Blocks.double_plant;
    }
}
