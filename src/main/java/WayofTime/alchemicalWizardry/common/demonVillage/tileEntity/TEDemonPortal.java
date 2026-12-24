package WayofTime.alchemicalWizardry.common.demonVillage.tileEntity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.common.block.BlockTeleposer;
import WayofTime.alchemicalWizardry.common.demonVillage.BuildingSchematic;
import WayofTime.alchemicalWizardry.common.demonVillage.BuildingSite;
import WayofTime.alchemicalWizardry.common.demonVillage.DemonBuilding;
import WayofTime.alchemicalWizardry.common.demonVillage.DemonCrosspath;
import WayofTime.alchemicalWizardry.common.demonVillage.DemonPortalRegistry;
import WayofTime.alchemicalWizardry.common.demonVillage.DemonVillagePath;
import WayofTime.alchemicalWizardry.common.demonVillage.DemonVillagePath.Int3AndBool;
import WayofTime.alchemicalWizardry.common.demonVillage.GridSpace;
import WayofTime.alchemicalWizardry.common.demonVillage.GridSpaceHolder;
import WayofTime.alchemicalWizardry.common.demonVillage.demonHoard.DemonPacketRegistry;
import WayofTime.alchemicalWizardry.common.demonVillage.demonHoard.DemonType;
import WayofTime.alchemicalWizardry.common.demonVillage.demonHoard.demon.IHoardDemon;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.common.protection.HarmlessEffects;
import WayofTime.alchemicalWizardry.common.tileEntity.TEBellJar;
import WayofTime.alchemicalWizardry.common.tileEntity.TEMasterStone;
import WayofTime.alchemicalWizardry.common.tileEntity.TEReagentConduit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class TEDemonPortal extends TileEntity
{
	public DemonType type = DemonType.FIRE;
	
	public static boolean printDebug = false;
	
	public static int limit = 10; //Cells of 5 blocks from the portal to every side
	
	public static int demonLimit = 25; //Living demons
	
	public static int growthHours = 24;
	public static int minPortalDistance = 256;
	public static int blocksPerTick = 400;
	
	private static final int ATTEMPTS = 20; //Random places looked at before the village takes a break
	private static final int MAX_FAILURES = 10; //Breaks in a row before the village is finished
	
    public static int buildingGridDelay = 25;
    public static int roadGridDelay = 10;
    public static int demonHoardDelay = 40;
    public static float demonRoadChance = 0.3f;
    public static float demonHouseChance = 0.6f;
    public static float demonPortalChance = 0.5f;
    public static float demonHoardChance = 0.8f;
    public static float portalTickRate = 1f;

    public static int[] tierCostList = new int[]{1500};
    
    public Set<IHoardDemon> hoardList = new HashSet(); //The loaded ones
    private final Map<UUID, int[]> hoard = new HashMap<UUID, int[]>(); //All living ones: chunk x, chunk z, checks without finding the demon there

    public static List<DemonBuilding> buildingList = new ArrayList();
    public Random rand = new Random();
    private GridSpace[][] area;

    private int negXRadius; //These variables indicate how much the grid has expanded from the 1x1
    private int posXRadius; //matrix in each direction
    private int negZRadius;
    private int posZRadius;

    private boolean isInitialized;

    public int houseCooldown;
    public int roadCooldown;
    public int tier; //Tier of the demon portal - Should select buildings 2 below to this
    public int demonHouseCooldown;
    public int demonHoardCooldown;
    
    public float pointPool;
    
    public String nextDemonPortalName = "";
    public ForgeDirection nextDemonPortalDirection = ForgeDirection.DOWN;
    
    public int buildingStage = -1;
    
    public int delayBeforeParty = 0;
    
    public int lockdownTimer;

    private String owner = "";
    private EntityPlayer builder;
    private long builderTime = -1;
    
    private BuildingSite site; //The building under construction
    private boolean waitingForChunks;
    private int roadPause;
    private int housePause;
    private int roadFailures;
    private int houseFailures;
    private long growthTicks;
    private boolean finished;
    private boolean registered;

    public TEDemonPortal()
    {
        super();

        negXRadius = posXRadius = negZRadius = posZRadius = 1;

        area = new GridSpace[negXRadius + posXRadius + 1][negZRadius + posZRadius + 1];
        for (int xIndex = -negXRadius; xIndex <= posXRadius; xIndex++)
        {
            for (int zIndex = -negZRadius; zIndex <= posZRadius; zIndex++)
            {
                if (Math.abs(xIndex) == 1 || Math.abs(zIndex) == 1)
                {
                    this.setGridSpace(xIndex, zIndex, new GridSpace(GridSpace.ROAD, 4));
                } else
                {
                    this.setGridSpace(xIndex, zIndex, new GridSpace());
                }
            }
        }

        isInitialized = false;

        this.setGridSpace(0, 0, new GridSpace(GridSpace.MAIN_PORTAL, yCoord));

        this.houseCooldown = 0;
        this.roadCooldown = 0;
        this.tier = 0;
        this.lockdownTimer = 0;
    }
    
    /** The player who opened the portal answers for the village. Without an owner nothing is built. */
    public void setOwner(String name)
    {
    	this.owner = name == null ? "" : name;
    	this.markDirty();
    }
    
    public String getOwner()
    {
    	return this.owner;
    }
    
    /** Is the place far enough from the other portals of this world. */
    public static boolean canOpenAt(World world, int x, int z)
    {
    	return minPortalDistance <= 0 || !DemonPortalRegistry.isNear(world, x, z, minPortalDistance);
    }
    
    private EntityPlayer getBuilder()
    {
    	if(builderTime != worldObj.getTotalWorldTime())
    	{
    		builderTime = worldObj.getTotalWorldTime();
    		builder = ClaimGuard.owner(worldObj, owner);
    	}
    	return builder;
    }
    
    /** May the village change this block: no unbreakable blocks, no tile entities, no foreign claims. Never loads a chunk. */
    public boolean canChange(int x, int y, int z)
    {
    	if(owner.isEmpty() || !worldObj.blockExists(x, y, z))
    	{
    		return false;
    	}
    	
    	Block block = worldObj.getBlock(x, y, z);
    	
    	if(block == ModBlocks.blockDemonPortal || block.getBlockHardness(worldObj, x, y, z) < 0)
    	{
    		return false;
    	}
    	
    	if(block.hasTileEntity(worldObj.getBlockMetadata(x, y, z)) && !this.isRitualLeftover(x, y, z))
    	{
    		return false;
    	}
    	
    	return ClaimGuard.canTouch(this.getBuilder(), worldObj, x, y, z);
    }
    
    /** The jars, the conduits and the master stone of the ritual stand where the portal building is going to be. */
    private boolean isRitualLeftover(int x, int y, int z)
    {
    	if(Math.abs(x - xCoord) > 7 || Math.abs(z - zCoord) > 7)
    	{
    		return false;
    	}
    	
    	TileEntity tile = worldObj.getTileEntity(x, y, z);
    	return tile instanceof TEBellJar || tile instanceof TEReagentConduit || tile instanceof TEMasterStone || tile instanceof ITilePortalNode;
    }
    
    public boolean canChangeAll(List<Int3> positions)
    {
    	for(Int3 pos : positions)
    	{
    		if(!this.canChange(pos.xCoord, pos.yCoord, pos.zCoord))
    		{
    			return false;
    		}
    	}
    	return true;
    }
    
    /** The only place where the village changes the world. */
    public boolean setVillageBlock(int x, int y, int z, Block block, int meta)
    {
    	return this.canChange(x, y, z) && worldObj.setBlock(x, y, z, block, meta, 3);
    }
    
    /** Roads and houses are still being added. */
    public boolean isGrowing()
    {
    	return !finished && !owner.isEmpty() && (growthHours <= 0 || growthTicks < growthHours * 72000L);
    }
    
    public boolean isLockedDown()
    {
    	return this.lockdownTimer > 0;
    }
    
    public float getRoadChance()
    {
    	if(isLockedDown() || !isGrowing())
    	{
    		return 0;
    	}
    	return demonRoadChance;
    }
    
    public float getHouseChance()
    {
    	if(isLockedDown() || !isGrowing())
    	{
    		return 0;
    	}
    	return demonHouseChance;
    }
    
    public float getDemonPortalChance()
    {
    	if(isLockedDown() || !isGrowing())
    	{
    		return 0;
    	}
    	return demonPortalChance;
    }
    
    public float getDemonHoardChance()
    {
    	return demonHoardChance;
    }
    
    public boolean decreaseRandomCooldown(int amount)
    {
    	float totalChance = 0;

    	Map<String, Float> map = new HashMap();
    	map.put("roadChance", this.getRoadChance());
    	map.put("houseChance", this.getHouseChance());
    	map.put("demonPortalChance", this.getDemonPortalChance());
    	map.put("demonHoardChance", this.getDemonHoardChance());
    	
    	String action = "";
    	
    	for(Entry<String, Float> entry : map.entrySet())
    	{
    		totalChance += entry.getValue();
    	}
    	
    	float pointer = rand.nextFloat() * totalChance;
    	
    	for(Entry<String, Float> entry : map.entrySet())
    	{
    		float value = entry.getValue();
    		if(pointer <= value)
    		{
    			action = entry.getKey();
    			break;
    		}else
    		{
    			pointer -= value;
    		}
    	}
    	
    	if(action.equals("roadChance"))
    	{
    		if(roadCooldown > 0)
    		{
        		roadCooldown -= amount;
    		}else
    		{
    			return false;
    		}
    	}else if(action.equals("houseChance"))
    	{
    		if(houseCooldown > 0)
    		{
        		houseCooldown -= amount;
    		}else
    		{
    			return false;
    		}
    	}else if(action.equals("demonPortalChance"))
    	{
    		demonHouseCooldown += amount;
    	}else if(action.equals("demonHoardChance"))
    	{
    		if(demonHoardCooldown > 0)
    		{
        		demonHoardCooldown -= amount;
    		}else
    		{
    			return false;
    		}
    	}
    	
    	return true;
    }
    
    public void notifyDemons(EntityLivingBase demon, EntityLivingBase target, double radius) //TODO
    {
    	this.lockdownTimer = 1000;
    	for(IHoardDemon thrallDemon : this.hoardList)
    	{
    		if(thrallDemon instanceof EntityCreature)
    		{
    			if(thrallDemon != demon && ((EntityCreature) thrallDemon).getAttackTarget() == null && !((EntityCreature) thrallDemon).isOnSameTeam(target))
    			{
    				double xf = demon.posX;
    				double yf = demon.posY;
    				double zf = demon.posZ;
    				
    				double xi = ((EntityCreature) thrallDemon).posX;
    				double yi = ((EntityCreature) thrallDemon).posY;
    				double zi = ((EntityCreature) thrallDemon).posZ;

    				if((xi-xf)*(xi-xf) + (yi-yf)*(yi-yf) + (zi-zf)*(zi-zf) <= radius*radius)
    				{
        				((EntityCreature) thrallDemon).setAttackTarget(target);
    				}else
    				{
    					((EntityCreature) thrallDemon).getNavigator().tryMoveToEntityLiving(target, 2);
    				}
    			}
    		}
    	}
    }
    
    public void notifyDemons(int xf, int yf, int zf, double radius)
    {
    	for(IHoardDemon thrallDemon : this.hoardList)
    	{
    		if(thrallDemon instanceof EntityCreature)
    		{
    			if(((EntityCreature) thrallDemon).getAttackTarget() == null)
    			{    				
    				double xi = ((EntityCreature) thrallDemon).posX;
    				double yi = ((EntityCreature) thrallDemon).posY;
    				double zi = ((EntityCreature) thrallDemon).posZ;

    				if((xi-xf)*(xi-xf) + (yi-yf)*(yi-yf) + (zi-zf)*(zi-zf) <= radius*radius)
    				{
    					((EntityCreature) thrallDemon).getNavigator().tryMoveToXYZ(xf, yf, zf, 1);
    				}
    			}
    		}
    	}
    }
    
    public void enthrallDemon(EntityLivingBase demon)
    {
    	if(demon instanceof IHoardDemon)
    	{
    		boolean enthrall = ((IHoardDemon) demon).thrallDemon(new Int3(this.xCoord, this.yCoord, this.zCoord));
    		if(enthrall)
    		{
        		this.hoardList.add((IHoardDemon)demon);
        		this.remember(demon);
    		}
    	}
    }
    
    private void remember(Entity demon)
    {
    	this.hoard.put(demon.getUniqueID(), new int[]{MathHelper.floor_double(demon.posX) >> 4, MathHelper.floor_double(demon.posZ) >> 4, 0});
    }
    
    /**
     * Finds the demons of this portal again and forgets the dead ones: a demon that was not found three times in a row although its chunk is
     * loaded. A demon in a chunk that is not loaded still counts.
     */
    private void updateHoard()
    {
    	this.hoardList.clear();
    	
    	for(Object object : worldObj.loadedEntityList)
    	{
    		if(object instanceof IHoardDemon && object instanceof EntityLivingBase && ((EntityLivingBase) object).isEntityAlive())
    		{
    			Int3 location = ((IHoardDemon) object).getPortalLocation();
    			
    			// the portal only moves up and down
    			if(location.xCoord == xCoord && location.zCoord == zCoord)
    			{
    				((IHoardDemon) object).setPortalLocation(new Int3(xCoord, yCoord, zCoord));
    				this.hoardList.add((IHoardDemon) object);
    				this.remember((Entity) object);
    			}
    		}
    	}
    	
    	for(Iterator<Entry<UUID, int[]>> iterator = this.hoard.entrySet().iterator(); iterator.hasNext(); )
    	{
    		int[] place = iterator.next().getValue();
    		
    		if(worldObj.blockExists(place[0] << 4, 64, place[1] << 4) && ++place[2] > 3)
    		{
    			iterator.remove();
    		}
    	}
    }

    public void initialize()
    {
        if (isInitialized)
        {
            return;
        }
        
        DemonType[] types = DemonType.values();
        this.type = types[rand.nextInt(types.length)];
        
        for (int xIndex = -negXRadius; xIndex <= posXRadius; xIndex++)
        {
            for (int zIndex = -negZRadius; zIndex <= posZRadius; zIndex++)
            {
                if (Math.abs(xIndex) == 1 || Math.abs(zIndex) == 1)
                {
                    this.setGridSpace(xIndex, zIndex, new GridSpace(GridSpace.ROAD, yCoord));
                } else if (xIndex == 0 && zIndex == 0)
                {
                    this.setGridSpace(0, 0, new GridSpace(GridSpace.MAIN_PORTAL, yCoord));
                } else
                {
                    this.setGridSpace(xIndex, zIndex, new GridSpace());
                }
            }
        }

        this.houseCooldown = TEDemonPortal.buildingGridDelay;
        this.roadCooldown = TEDemonPortal.roadGridDelay;
        this.demonHoardCooldown = TEDemonPortal.demonHoardDelay;
        
        this.createRandomRoad();
        
        if (this.createRandomBuilding(DemonBuilding.BUILDING_PORTAL, tier) >= 1)
        {
        	this.buildingStage = 0;
        }

        isInitialized = true;
    }
    
    public void createParty()
    {
    	HarmlessEffects.explosion(worldObj, this.getBuilder(), null, xCoord + rand.nextInt(10) - rand.nextInt(10), yCoord, zCoord + rand.nextInt(10) - rand.nextInt(10), 5*rand.nextFloat());
    }

    public void start()
    {
    	DemonPortalRegistry.remove(worldObj, xCoord, yCoord, zCoord);
    	
    	if(owner.isEmpty() || !canOpenAt(worldObj, xCoord, zCoord))
    	{
    		AlchemicalWizardry.logger.warn("The demon portal at " + xCoord + ", " + yCoord + ", " + zCoord + " stays closed: " + (owner.isEmpty() ? "it has no owner" : "another portal is too close"));
    		return;
    	}
    	this.delayBeforeParty = 200;
    }
    
    /**
     * Randomly increase one of the cooldowns such that a road, house, or a demon portal tier is caused. Demons are also randomly spawned via this mechanic.
     */
    @Override
    public void updateEntity()
    {
    	if(worldObj.isRemote)
    	{
    		return;
    	}
    	
    	if(!registered && (delayBeforeParty > 0 || isInitialized))
    	{
    		DemonPortalRegistry.add(worldObj, xCoord, yCoord, zCoord);
    		registered = true;
    	}
    	
    	if(this.delayBeforeParty > 0)
        {
        	this.delayBeforeParty--;
        	
        	if(rand.nextInt(20) == 0)
        	{
            	this.createParty();
        	}
        	
        	if(delayBeforeParty <= 0)
        	{
        		HarmlessEffects.explosion(worldObj, this.getBuilder(), null, xCoord, yCoord, zCoord, 15);
        		this.initialize();
        	}
        	
        	return;
        }
    	
        if (!isInitialized)
        {
            return;
        }
        
        if(worldObj.getTotalWorldTime() % 20 == 0)
        {
        	this.updateHoard();
        }
        
        if(this.isGrowing())
        {
        	growthTicks++;
        }
        
        lockdownTimer = Math.max(0, this.lockdownTimer - 1);
        this.incrementPoints();
        this.assignPoints();
        
        if(printDebug)
        AlchemicalWizardry.logger.info("Roads: " + roadCooldown + " Buildings: " + houseCooldown + " Lockdown: " + lockdownTimer);

        if(site != null)
        {
        	if(site.isLoaded(worldObj) && site.build(this, worldObj, blocksPerTick))
        	{
        		if(site.doorPath != null)
        		{
        			site.doorPath.constructFullPath(this, worldObj, this.getRoadStepClearance());
        		}
        		site = null;
        	}
        	this.markDirty();
        	return;
        }

        if(buildingStage >= 0 && buildingStage <=2)
        {
        	if(printDebug)
        	AlchemicalWizardry.logger.info("BuildingStage = " + buildingStage);
        	if(printDebug)
        	AlchemicalWizardry.logger.info("Tier = " + this.tier);
        	this.buildingStage = this.createPortalBuilding(buildingStage, nextDemonPortalName, tier);
        	return;
        }

        if(this.isGrowing())
        {
        	this.grow();
        }
        
        if(this.demonHoardCooldown <= 0) //TODO
        {
        	if(this.hoard.size() < demonLimit)
        	{
        		int complexityCost = this.createRandomDemonHoard(this, tier, this.type, this.isLockedDown());
            	if(complexityCost > 0)
            	{
            		this.demonHoardCooldown += TEDemonPortal.demonHoardDelay * complexityCost;
            	}
        	}
        }

        if(this.isGrowing() && this.tier < tierCostList.length && this.demonHouseCooldown > tierCostList[this.tier])
        {
            this.tier++;

            if (this.createRandomBuilding(DemonBuilding.BUILDING_PORTAL, tier) >= 1)
            {
            	this.buildingStage = 0;
            }
        }

        
//        this.houseCooldown = Math.max(0, this.houseCooldown - 1); //Current dummy implementation of the increasing costs
//        this.roadCooldown = Math.max(0, this.roadCooldown - 1);
    }
    
    /** Adds a road and a house when they are due. When there is no place for them the village waits, after many failures it is finished. */
    private void grow()
    {
        roadPause = Math.max(0, roadPause - 1);
        housePause = Math.max(0, housePause - 1);
        
        if(this.roadCooldown <= 0 && roadPause == 0)
        {
            waitingForChunks = false;
            int roadsMade = 0;
            
            for(int i = 0; i < ATTEMPTS && roadsMade <= 0; i++)
            {
                roadsMade = this.createRandomRoad();
            }
            
            if (roadsMade > 0)
            {
                this.roadCooldown = TEDemonPortal.roadGridDelay * roadsMade;
                this.roadFailures = 0;
            }else
            {
                this.roadPause = 600 + rand.nextInt(601);
                this.roadFailures += waitingForChunks ? 0 : 1;
            }
        }
        
        if(this.houseCooldown <= 0 && housePause == 0)
        {
            waitingForChunks = false;
            int gridsUsed = 0;
            
            for(int i = 0; i < ATTEMPTS && gridsUsed <= 0; i++)
            {
                gridsUsed = this.createRandomBuilding(DemonBuilding.BUILDING_HOUSE, tier);
            }
            
            if (gridsUsed > 0)
            {
                this.houseCooldown = TEDemonPortal.buildingGridDelay * gridsUsed;
                this.houseFailures = 0;
            }else
            {
                this.housePause = 600 + rand.nextInt(601);
                this.houseFailures += waitingForChunks ? 0 : 1;
            }
        }
        
        if(roadFailures >= MAX_FAILURES && houseFailures >= MAX_FAILURES)
        {
            finished = true;
        }
    }
    
    public void assignPoints()
    {
    	if((int)this.pointPool > 0)
    	{
    		if(this.decreaseRandomCooldown((int)this.pointPool))
    		{
        		this.pointPool -= (int)this.pointPool;
    		}
    	}
    }
    
    public void incrementPoints()
    {
    	this.pointPool += portalTickRate;
    }

    @Override
    public void readFromNBT(NBTTagCompound par1NBTTagCompound)
    {
        super.readFromNBT(par1NBTTagCompound);
        this.negXRadius = par1NBTTagCompound.getInteger("negXRadius");
        this.negZRadius = par1NBTTagCompound.getInteger("negZRadius");
        this.posXRadius = par1NBTTagCompound.getInteger("posXRadius");
        this.posZRadius = par1NBTTagCompound.getInteger("posZRadius");
        this.houseCooldown = par1NBTTagCompound.getInteger("houseCooldown");
        this.roadCooldown = par1NBTTagCompound.getInteger("roadCooldown");
        this.demonHoardCooldown = par1NBTTagCompound.getInteger("demonHoardCooldown");

        area = new GridSpace[negXRadius + posXRadius + 1][negZRadius + posZRadius + 1];

        NBTTagList tagList = par1NBTTagCompound.getTagList("Grid", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < tagList.tagCount(); i++)
        {
            int length = (negZRadius + posZRadius + 1);

            int x = i / length;
            int z = i % length;

            NBTTagCompound tag = tagList.getCompoundTagAt(i);
            GridSpace space = GridSpace.getGridFromTag(tag);

            area[x][z] = space;
        }

        this.isInitialized = par1NBTTagCompound.getBoolean("init");

        this.tier = par1NBTTagCompound.getInteger("tier");
        this.demonHouseCooldown = par1NBTTagCompound.getInteger("demonHouseCooldown");
        
        this.nextDemonPortalName = par1NBTTagCompound.getString("nextDemonPortalName");
        this.buildingStage = par1NBTTagCompound.getInteger("buildingStage");
        this.nextDemonPortalDirection = ForgeDirection.getOrientation(par1NBTTagCompound.getInteger("nextDemonPortalDirection"));
        
        this.pointPool = par1NBTTagCompound.getFloat("pointPool");
        this.lockdownTimer = par1NBTTagCompound.getInteger("lockdownTimer");
        this.delayBeforeParty = par1NBTTagCompound.getInteger("delayBeforeParty");
        this.type = DemonType.valueOf(par1NBTTagCompound.getString("demonType"));
        
        this.owner = par1NBTTagCompound.getString("owner");
        this.growthTicks = par1NBTTagCompound.getLong("growthTicks");
        this.finished = par1NBTTagCompound.getBoolean("finished");
        this.roadPause = par1NBTTagCompound.getInteger("roadPause");
        this.housePause = par1NBTTagCompound.getInteger("housePause");
        this.roadFailures = par1NBTTagCompound.getInteger("roadFailures");
        this.houseFailures = par1NBTTagCompound.getInteger("houseFailures");
        this.site = par1NBTTagCompound.hasKey("site") ? BuildingSite.readFromNBT(par1NBTTagCompound.getCompoundTag("site")) : null;
        
        this.hoard.clear();
        NBTTagList hoardTag = par1NBTTagCompound.getTagList("hoard", Constants.NBT.TAG_COMPOUND);
        
        for (int i = 0; i < hoardTag.tagCount(); i++)
        {
            NBTTagCompound tag = hoardTag.getCompoundTagAt(i);
            this.hoard.put(new UUID(tag.getLong("most"), tag.getLong("least")), new int[]{tag.getInteger("x"), tag.getInteger("z"), 0});
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound par1NBTTagCompound)
    {
        super.writeToNBT(par1NBTTagCompound);
        par1NBTTagCompound.setInteger("negXRadius", negXRadius);
        par1NBTTagCompound.setInteger("negZRadius", negZRadius);
        par1NBTTagCompound.setInteger("posXRadius", posXRadius);
        par1NBTTagCompound.setInteger("posZRadius", posZRadius);
        par1NBTTagCompound.setInteger("houseCooldown", houseCooldown);
        par1NBTTagCompound.setInteger("roadCooldown", roadCooldown);
        par1NBTTagCompound.setInteger("demonHoardCooldown", demonHoardCooldown);

        NBTTagList gridList = new NBTTagList();

        for (int i = 0; i <= negXRadius + posXRadius; i++)
        {
            for (int j = 0; j <= negZRadius + posZRadius; j++)
            {
                GridSpace space = area[i][j];
                NBTTagCompound nextTag;

                if (space == null)
                {
                    nextTag = new GridSpace().getTag();
                } else
                {
                    nextTag = space.getTag();
                }

                gridList.appendTag(nextTag);
            }
        }

        par1NBTTagCompound.setTag("Grid", gridList);

        par1NBTTagCompound.setBoolean("init", this.isInitialized);
        par1NBTTagCompound.setInteger("tier", this.tier);
        par1NBTTagCompound.setInteger("demonHouseCooldown", this.demonHouseCooldown);
        
        par1NBTTagCompound.setString("nextDemonPortalName", nextDemonPortalName);
        par1NBTTagCompound.setInteger("buildingStage", buildingStage);
        
        par1NBTTagCompound.setInteger("nextDemonPortalDirection", this.nextDemonPortalDirection.ordinal());
        par1NBTTagCompound.setFloat("pointPool", pointPool);
        par1NBTTagCompound.setInteger("lockdownTimer", this.lockdownTimer);
        par1NBTTagCompound.setInteger("delayBeforeParty", delayBeforeParty);
        par1NBTTagCompound.setString("demonType", this.type.toString());
        
        par1NBTTagCompound.setString("owner", owner);
        par1NBTTagCompound.setLong("growthTicks", growthTicks);
        par1NBTTagCompound.setBoolean("finished", finished);
        par1NBTTagCompound.setInteger("roadPause", roadPause);
        par1NBTTagCompound.setInteger("housePause", housePause);
        par1NBTTagCompound.setInteger("roadFailures", roadFailures);
        par1NBTTagCompound.setInteger("houseFailures", houseFailures);
        
        if (site != null)
        {
            par1NBTTagCompound.setTag("site", site.writeToNBT(new NBTTagCompound()));
        }
        
        NBTTagList hoardTag = new NBTTagList();
        
        for (Entry<UUID, int[]> entry : this.hoard.entrySet())
        {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setLong("most", entry.getKey().getMostSignificantBits());
            tag.setLong("least", entry.getKey().getLeastSignificantBits());
            tag.setInteger("x", entry.getValue()[0]);
            tag.setInteger("z", entry.getValue()[1]);
            hoardTag.appendTag(tag);
        }
        
        par1NBTTagCompound.setTag("hoard", hoardTag);
    }

    public int createRandomDemonHoard(TEDemonPortal teDemonPortal, int tier, DemonType type, boolean spawnGuardian)
    {
    	int next = rand.nextInt(4);
        ForgeDirection dir;

        switch (next)
        {
            case 0:
                dir = ForgeDirection.NORTH;
                break;
            case 1:
                dir = ForgeDirection.SOUTH;
                break;
            case 2:
                dir = ForgeDirection.EAST;
                break;
            case 3:
                dir = ForgeDirection.WEST;
                break;
            default:
                dir = ForgeDirection.NORTH;
        }

        Int3 road = findRoadSpaceFromDirection(dir, (rand.nextInt(negXRadius + negZRadius + posXRadius + posZRadius)) + 1);
        //0, 0 is the portal itself: no road was found
        if(road.xCoord == 0 && road.zCoord == 0 || !worldObj.blockExists(xCoord + road.xCoord * 5, road.yCoord + 1, zCoord + road.zCoord * 5))
        {
        	return 0;
        }
        
        if(TEDemonPortal.printDebug)
        System.out.println("Spawning Demons");
        
    	return DemonPacketRegistry.spawnDemons(teDemonPortal, worldObj, xCoord + road.xCoord * 5, road.yCoord + 1, zCoord + road.zCoord * 5, type, tier, spawnGuardian);
    }
    
    public int createRandomRoad() //Return the number of road spaces
    {
        int next = rand.nextInt(4);
        ForgeDirection dir;

        switch (next)
        {
            case 0:
                dir = ForgeDirection.NORTH;
                break;
            case 1:
                dir = ForgeDirection.SOUTH;
                break;
            case 2:
                dir = ForgeDirection.EAST;
                break;
            case 3:
                dir = ForgeDirection.WEST;
                break;
            default:
                dir = ForgeDirection.NORTH;
        }

        Int3 road = findRoadSpaceFromDirection(dir, (rand.nextInt(negXRadius + negZRadius + posXRadius + posZRadius)) + 1);

        int x = road.xCoord;
        int yLevel = road.yCoord;
        int z = road.zCoord;

        if(printDebug)
        AlchemicalWizardry.logger.info("X: " + x + " Z: " + z + " Direction: " + dir.toString());

        List<ForgeDirection> directions = this.findValidExtentionDirection(x, z);

        if (directions.size() <= 0)
        {
            return 0;
        }

        int maxDistance = 5;

        int distance = 0;
        ForgeDirection dominantDirection = null;

        for (ForgeDirection direction : directions)
        {
            int amt = this.getLength(direction, maxDistance, x, z);
            if (amt > distance)
            {
                distance = amt;
                dominantDirection = direction;
            } else if (amt == distance && rand.nextBoolean())
            {
                dominantDirection = direction;
            }
        }

        if (dominantDirection == null)
        {
            return 0;
        }
        if(printDebug)
        AlchemicalWizardry.logger.info("I got here!");
        if(printDebug)
        AlchemicalWizardry.logger.info("Distance: " + distance + " Direction: " + dominantDirection.toString() + " yLevel: " + yLevel);

        return this.createGriddedRoad(x, yLevel, z, dominantDirection, distance + 1, true);
    }

    public List<ForgeDirection> findValidExtentionDirection(int x, int z)
    {
        List<ForgeDirection> directions = new LinkedList();

        if (this.getGridSpace(x, z) == null || !this.getGridSpace(x, z).isRoadSegment())
        {
            return directions;
        }

        GridSpace nextGrid = this.getGridSpace(x + 1, z);
        if (nextGrid.isEmpty())
        {
            directions.add(ForgeDirection.EAST);
        }

        nextGrid = this.getGridSpace(x - 1, z);
        if (nextGrid.isEmpty())
        {
            directions.add(ForgeDirection.WEST);
        }

        nextGrid = this.getGridSpace(x, z + 1);
        if (nextGrid.isEmpty())
        {
            directions.add(ForgeDirection.SOUTH);
        }

        nextGrid = this.getGridSpace(x, z - 1);
        if (nextGrid.isEmpty())
        {
            directions.add(ForgeDirection.NORTH);
        }

        return directions;
    }

    public int getLength(ForgeDirection dir, int maxLength, int x, int z) //Number of spaces forward
    {
        for (int i = 1; i <= maxLength; i++)
        {
            if (Math.abs(x + i * dir.offsetX) > limit || Math.abs(z + i * dir.offsetZ) > limit)
            {
                return i - 1;
            }

            GridSpace space = this.getGridSpace(x + i * dir.offsetX, z + i * dir.offsetZ);
            if (space.isEmpty())
            {
                for (int k = 1; k <= this.getRoadSpacer(); k++)
                {
                    GridSpace space1 = this.getGridSpace(x + i * dir.offsetX + dir.offsetZ * k, z + i * dir.offsetZ + dir.offsetX * k);
                    GridSpace space2 = this.getGridSpace(x + i * dir.offsetX - dir.offsetZ * k, z + i * dir.offsetZ - dir.offsetX * k);

                    if (space1.isRoadSegment() || space2.isRoadSegment())
                    {
                        return i - 1;
                    }
                }

                continue;
            }
            if (space.isRoadSegment())
            {
                return i;
            } else
            {
                return i - 1;
            }
        }
        return maxLength;
    }

    public Int3 findRoadSpaceFromDirection(ForgeDirection dir, int amount) //TODO
    {
        int index = 0;
        if (dir == ForgeDirection.NORTH)
        {
        	if(printDebug)
            System.out.print("NORTH!");
            for (int i = Math.max(0, -limit + negZRadius); i <= negZRadius + Math.min(posZRadius, limit); i++)
            {
                for (int j = Math.max(0, -limit + negXRadius); j <= negXRadius + Math.min(posXRadius, limit); j++)
                {
                    GridSpace space = area[j][i];
                    if (space.isRoadSegment())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(j - negXRadius, space.getYLevel(), i - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.SOUTH)
        {
            for (int i = negZRadius + Math.min(posZRadius, limit); i >= Math.max(0, -limit + negZRadius); i--)
            {
                for (int j = Math.max(0, -limit + negXRadius); j <= negXRadius + Math.min(posXRadius, limit); j++)
                {
                    GridSpace space = area[j][i];
                    if (space.isRoadSegment())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(j - negXRadius, space.getYLevel(), i - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.EAST)
        {
            for (int i = negXRadius + Math.min(posXRadius, limit); i >= Math.max(0, -limit + negXRadius); i--)
            {
                for (int j = Math.max(0, -limit + negZRadius); j <= negZRadius + Math.min(posZRadius, limit); j++)
                {
                    GridSpace space = area[i][j];
                    if (space.isRoadSegment())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(i - negXRadius, space.getYLevel(), j - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.WEST)
        {
            for (int i = Math.max(0, -limit + negXRadius); i <= negXRadius + Math.min(posXRadius, limit); i++)
            {
                for (int j = Math.max(0, -limit + negZRadius); j <= negZRadius + Math.min(posZRadius, limit); j++)
                {
                    GridSpace space = area[i][j];
                    if (space.isRoadSegment())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(i - negXRadius, space.getYLevel(), j - negZRadius);
                        }
                    }
                }
            }
        }

        return new Int3(0, 0, 0);
    }

    public Int3 findEmptySpaceNearRoad(ForgeDirection dir, int amount, int closeness)
    {
        int index = 0;
        if (dir == ForgeDirection.NORTH)
        {
        	if(printDebug)
            System.out.print("NORTH!");
            for (int i = 0; i <= negZRadius + posZRadius; i++)
            {
                for (int j = 0; j <= negXRadius + posXRadius; j++)
                {
                    GridSpace space = area[j][i];
                    if (space.isEmpty())
                    {
                        int yLevel = this.findNearestRoadYLevel(j - negXRadius, i - negZRadius, closeness);
                        if (yLevel == -1)
                        {
                            continue;
                        }
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(j - negXRadius, yLevel, i - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.SOUTH)
        {
            for (int i = negZRadius + posZRadius; i >= 0; i--)
            {
                for (int j = 0; j <= negXRadius + posXRadius; j++)
                {
                    GridSpace space = area[j][i];
                    int yLevel = this.findNearestRoadYLevel(j - negXRadius, i - negZRadius, closeness);
                    if (yLevel == -1)
                    {
                        continue;
                    }
                    if (space.isEmpty())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(j - negXRadius, yLevel, i - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.EAST)
        {
            for (int i = negXRadius + posXRadius; i >= 0; i--)
            {
                for (int j = 0; j <= negZRadius + posZRadius; j++)
                {
                    GridSpace space = area[i][j];
                    int yLevel = this.findNearestRoadYLevel(i - negXRadius, j - negZRadius, closeness);
                    if (yLevel == -1)
                    {
                        continue;
                    }
                    if (space.isEmpty())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(i - negXRadius, yLevel, j - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.WEST)
        {
            for (int i = 0; i <= negXRadius + posXRadius; i++)
            {
                for (int j = 0; j <= negZRadius + posZRadius; j++)
                {
                    GridSpace space = area[i][j];
                    int yLevel = this.findNearestRoadYLevel(i - negXRadius, j - negZRadius, closeness);
                    if (yLevel == -1)
                    {
                        continue;
                    }
                    if (space.isEmpty())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(i - negXRadius, yLevel, j - negZRadius);
                        }
                    }
                }
            }
        }

        return new Int3(0, 0, 0);
    }

    public Int3 findEmptySpaceFromDirection(ForgeDirection dir, int amount)
    {
        int index = 0;
        if (dir == ForgeDirection.NORTH)
        {
        	if(printDebug)
            System.out.print("NORTH!");
            for (int i = 0; i <= negZRadius + posZRadius; i++)
            {
                for (int j = 0; j <= negXRadius + posXRadius; j++)
                {
                    GridSpace space = area[j][i];
                    if (space.isEmpty())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(j - negXRadius, space.getYLevel(), i - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.SOUTH)
        {
            for (int i = negZRadius + posZRadius; i >= 0; i--)
            {
                for (int j = 0; j <= negXRadius + posXRadius; j++)
                {
                    GridSpace space = area[j][i];
                    if (space.isEmpty())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(j - negXRadius, space.getYLevel(), i - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.EAST)
        {
            for (int i = negXRadius + posXRadius; i >= 0; i--)
            {
                for (int j = 0; j <= negZRadius + posZRadius; j++)
                {
                    GridSpace space = area[i][j];
                    if (space.isEmpty())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(i - negXRadius, space.getYLevel(), j - negZRadius);
                        }
                    }
                }
            }
        } else if (dir == ForgeDirection.WEST)
        {
            for (int i = 0; i <= negXRadius + posXRadius; i++)
            {
                for (int j = 0; j <= negZRadius + posZRadius; j++)
                {
                    GridSpace space = area[i][j];
                    if (space.isEmpty())
                    {
                        index++;
                        if (index >= amount)
                        {
                            return new Int3(i - negXRadius, space.getYLevel(), j - negZRadius);
                        }
                    }
                }
            }
        }

        return new Int3(0, 0, 0);
    }

    public int createGriddedRoad(int gridXi, int yi, int gridZi, ForgeDirection dir, int gridLength, boolean convertStarter) //Total grid length
    {
        if (gridLength == 0 || gridLength == 1)
        {
            return 0;
        }

        int initGridX = gridXi;
        int initGridZ = gridZi;
        int initY = yi;

        if (convertStarter)
        {
            this.setGridSpace(initGridX, initGridZ, new GridSpace(GridSpace.CROSSROAD, initY));

            DemonCrosspath crosspath = new DemonCrosspath(xCoord + initGridX * 5, initY, zCoord + initGridZ * 5);
            crosspath.createCrosspath(worldObj);
        }

        for (int index = 0; index < gridLength - 1; index++)
        {
            DemonVillagePath path = new DemonVillagePath(xCoord + initGridX * 5, initY, zCoord + initGridZ * 5, dir, 6);

            if (!path.isLoaded(worldObj))
            {
                waitingForChunks = true;
                return index;
            }

            Int3AndBool temp = path.constructFullPath(this, worldObj, this.getRoadStepClearance());

            if (temp.refused)
            {
                if (this.getGridSpace(initGridX + dir.offsetX, initGridZ + dir.offsetZ).isEmpty())
                {
                    this.setGridSpace(initGridX + dir.offsetX, initGridZ + dir.offsetZ, new GridSpace(GridSpace.BLOCKED, -1));
                }
                return index;
            }

            Int3 next = temp.coords;

            if (next != null)
            {
                initY = next.yCoord;
                if(printDebug)
                AlchemicalWizardry.logger.info("" + initY);
            }
            
            if(!temp.bool)
            {
            	return index;
            }

            initGridX += dir.offsetX;
            initGridZ += dir.offsetZ;

            if (!this.getGridSpace(initGridX, initGridZ).isRoadSegment())
            {
                this.setGridSpace(initGridX, initGridZ, new GridSpace(GridSpace.ROAD, initY));
            }
        }
        
        return gridLength - 1;
    }

    public void expandAreaInNegX()
    {
        GridSpace[][] newGrid = new GridSpace[negXRadius + posXRadius + 2][negZRadius + posZRadius + 1];
        for (int i = 0; i <= negZRadius + posZRadius; i++)
        {
            newGrid[0][i] = new GridSpace();
        }

        for (int i = 0; i <= negXRadius + posXRadius; i++)
        {
            for (int j = 0; j <= negZRadius + posZRadius; j++)
            {
                newGrid[i + 1][j] = area[i][j];
            }
        }

        area = newGrid;
        negXRadius += 1;
    }

    public void expandAreaInPosX()
    {
        GridSpace[][] newGrid = new GridSpace[negXRadius + posXRadius + 2][negZRadius + posZRadius + 1];

        for (int i = 0; i <= negZRadius + posZRadius; i++)
        {
            newGrid[negXRadius + posXRadius + 1][i] = new GridSpace();
        }

        for (int i = 0; i <= negXRadius + posXRadius; i++)
        {
            for (int j = 0; j <= negZRadius + posZRadius; j++)
            {
                newGrid[i][j] = area[i][j];
            }
        }

        area = newGrid;
        posXRadius += 1;
    }

    public void expandAreaInNegZ()
    {
        GridSpace[][] newGrid = new GridSpace[negXRadius + posXRadius + 1][negZRadius + posZRadius + 2];

        if(printDebug)
        AlchemicalWizardry.logger.info("x " + newGrid.length + "z " + newGrid[0].length);

        for (int i = 0; i <= negXRadius + posXRadius; i++)
        {
            newGrid[i][0] = new GridSpace();
        }

        for (int i = 0; i <= negXRadius + posXRadius; i++)
        {
            for (int j = 0; j <= negZRadius + posZRadius; j++)
            {
                newGrid[i][j + 1] = area[i][j];
            }
        }

        area = newGrid;
        negZRadius += 1;
    }

    public void expandAreaInPosZ()
    {
        GridSpace[][] newGrid = new GridSpace[negXRadius + posXRadius + 1][negZRadius + posZRadius + 2];

        for (int i = 0; i <= negXRadius + posXRadius; i++)
        {
            newGrid[i][negZRadius + posZRadius + 1] = new GridSpace();
        }

        for (int i = 0; i <= negXRadius + posXRadius; i++)
        {
            for (int j = 0; j <= negZRadius + posZRadius; j++)
            {
                newGrid[i][j] = area[i][j];
            }
        }

        area = newGrid;
        posZRadius += 1;
    }

    public GridSpace getGridSpace(int x, int z)
    {
        if (x > posXRadius || x < -negXRadius || z > posZRadius || z < -negZRadius)
        {
            return new GridSpace();
        } else
        {
            return (area[x + negXRadius][z + negZRadius]);
        }
    }

    public void setGridSpace(int x, int z, GridSpace space)
    {
        if (x > posXRadius)
        {
            this.expandAreaInPosX();
            this.setGridSpace(x, z, space);
        } else if (x < -negXRadius)
        {
            this.expandAreaInNegX();
            this.setGridSpace(x, z, space);
        } else if (z > posZRadius)
        {
            this.expandAreaInPosZ();
            this.setGridSpace(x, z, space);
        } else if (z < -negZRadius)
        {
            this.expandAreaInNegZ();
            this.setGridSpace(x, z, space);
        } else
        {
            area[x + negXRadius][z + negZRadius] = space;
        }
    }

    public void rightClickBlock(EntityPlayer player, int side)
    {
//        if (worldObj.isRemote)
//        {
//            return;
//        }
//
//        this.initialize();
//
//        if (ForgeDirection.getOrientation(side) == ForgeDirection.UP)
//        {
//            this.createRandomBuilding(DemonBuilding.BUILDING_HOUSE, 0);
//        } else if (ForgeDirection.getOrientation(side) == ForgeDirection.DOWN)
//        {
//            this.createRandomBuilding(DemonBuilding.BUILDING_PORTAL, 0);
//        } else
//        {
//            this.createRandomRoad();
//        }
    }

    public int createRandomBuilding(int type, int tier)
    {
        switch (type)
        {
            case DemonBuilding.BUILDING_HOUSE:
                return this.createRandomHouse(tier);
            case DemonBuilding.BUILDING_PORTAL:
                return this.createPortalBuilding(tier);
        }

        return 0;
    }

    public int createPortalBuilding(int buildingTier) //TODO Telepose block next time, then build the new building.
    {
    	if(printDebug)
    	AlchemicalWizardry.logger.info("Hello, I am here!");
        int x = 0;
        int z = 0;

//        GridSpace home = this.getGridSpace(x, z);
//        int yLevel = home.getYLevel();

//        GridSpaceHolder grid = this.createGSH();

        List<ForgeDirection> directions = new ArrayList();

        for (int i = 2; i < 6; i++)
        {
            ForgeDirection testDir = ForgeDirection.getOrientation(i);
            directions.add(testDir);
        }

        if (directions.isEmpty())
        {
            return 0;
        }

        HashMap<ForgeDirection, List<DemonBuilding>> schemMap = new HashMap();

        for (ForgeDirection nextDir : directions)
        {
            for (DemonBuilding build : TEDemonPortal.buildingList)
            {
                if (build.buildingType != DemonBuilding.BUILDING_PORTAL || build.buildingTier != buildingTier)
                {
                    continue;
                }
                if (schemMap.containsKey(nextDir))
                {
                    schemMap.get(nextDir).add(build);
                } else
                {
                    schemMap.put(nextDir, new ArrayList());
                    schemMap.get(nextDir).add(build);
                }
            }
        }

        if (schemMap.keySet().isEmpty())
        {
            return 0;
        }

        ForgeDirection chosenDirection = (ForgeDirection) schemMap.keySet().toArray()[new Random().nextInt(schemMap.keySet().size())];
        DemonBuilding build = schemMap.get(chosenDirection).get(new Random().nextInt(schemMap.get(chosenDirection).size()));
//        Int3 portalSpace = build.getDoorSpace(chosenDirection);

        this.nextDemonPortalDirection = chosenDirection;
        this.nextDemonPortalName = build.getName();

//        build.destroyAllInField(worldObj, xCoord + (x) * 5, yLevel, zCoord + (z) * 5, chosenDirection.getOpposite());
//        
//        int yOffset = portalSpace.yCoord;
//        build.buildAll(worldObj, xCoord + (x) * 5, yLevel, zCoord + (z) * 5, chosenDirection.getOpposite());
//        build.setAllGridSpaces(x, z, yLevel, chosenDirection.getOpposite(), GridSpace.MAIN_PORTAL, grid);
//        this.loadGSH(grid);

        return build.getNumberOfGridSpaces();
    }
    
    /**
     * The Stage is at what point the portal is in reacting to the creation of the Demon Portal. 
     * Stage == 0 means the whole footprint is checked, nothing is touched if a part of it must not be changed
     * Stage == 1 means to telepose the portal
     * Stage == 2 means the teleposition is complete and that the building may be constructed
     * 
     * @return the next stage, -1 if there will be no building
     */
    public int createPortalBuilding(int stage, String name, int tier)
    {
    	for(DemonBuilding build : TEDemonPortal.buildingList)
    	{
    		if(build.buildingType != DemonBuilding.BUILDING_PORTAL || build.buildingTier != tier || !build.getName().equals(this.nextDemonPortalName))
    		{
    			continue;
    		}
    		
    		int yLevel = this.getGridSpace(0, 0).getYLevel();
    		int yDestination = yLevel + build.getDoorSpace(this.nextDemonPortalDirection).yCoord;
    		ForgeDirection direction = this.nextDemonPortalDirection.getOpposite();
    		
    		switch(stage)
    		{
    		case 0:
    			BuildingSite plan = new BuildingSite(build, xCoord, yLevel, zCoord, direction);
    			
    			if(!plan.isLoaded(worldObj))
    			{
    				return 0;
    			}
    			
    			return plan.findRefusal(this, worldObj) == null && (yCoord == yDestination || this.canChange(xCoord, yDestination, zCoord)) ? 1 : -1;
    			
    		case 1:
    			//The moved portal is a new tile entity, it goes on from this stage
    			return yCoord == yDestination || BlockTeleposer.swapBlocks(this, worldObj, worldObj, xCoord, yCoord, zCoord, xCoord, yDestination, zCoord) ? 2 : -1;
    			
    		default:
    			GridSpaceHolder grid = this.createGSH();
    			build.setAllGridSpaces(0, 0, yLevel, direction, GridSpace.MAIN_PORTAL, grid);
    			this.loadGSH(grid);
    			this.site = new BuildingSite(build, xCoord, yLevel, zCoord, direction);
    			return -1;
    		}
    	}
    	
    	return -1;
    }

    public int createRandomHouse(int buildingTier)
    {
        int next = rand.nextInt(4);
        ForgeDirection dir;

        switch (next)
        {
            case 0:
                dir = ForgeDirection.NORTH;
                break;
            case 1:
                dir = ForgeDirection.SOUTH;
                break;
            case 2:
                dir = ForgeDirection.EAST;
                break;
            case 3:
                dir = ForgeDirection.WEST;
                break;
            default:
                dir = ForgeDirection.NORTH;
        }

        Int3 space = this.findRoadSpaceFromDirection(dir, (rand.nextInt(negXRadius + negZRadius + posXRadius + posZRadius)) + 1); // Second: 1 *

        int x = space.xCoord;
        int z = space.zCoord;
        int yLevel = space.yCoord;

        if(printDebug)
        AlchemicalWizardry.logger.info("Road space - x: " + x + " z: " + z);

        GridSpaceHolder grid = this.createGSH();

        if (!this.getGridSpace(x, z).isRoadSegment())
        {
            return 0;
        }

        List<ForgeDirection> directions = new ArrayList();

        for (int i = 2; i < 6; i++)
        {
            ForgeDirection testDir = ForgeDirection.getOrientation(i);
            if (this.getGridSpace(x + testDir.offsetX, z + testDir.offsetZ).isEmpty())
            {
                directions.add(testDir);
            }
        }

        if (directions.isEmpty())
        {
            return 0;
        }

        HashMap<ForgeDirection, List<DemonBuilding>> schemMap = new HashMap();

        for (ForgeDirection nextDir : directions)
        {
            for (DemonBuilding build : TEDemonPortal.buildingList)
            {
                if (build.buildingTier != buildingTier || build.buildingType != DemonBuilding.BUILDING_HOUSE)
                {
                    continue;
                }
                Int3 offsetSpace = build.getGridOffsetFromRoad(nextDir, yLevel);
                int xOff = offsetSpace.xCoord;
                int zOff = offsetSpace.zCoord;

                if (build.isValid(grid, x + xOff, z + zOff, nextDir.getOpposite()))
                {
                    if (schemMap.containsKey(nextDir))
                    {
                        schemMap.get(nextDir).add(build);
                    } else
                    {
                        schemMap.put(nextDir, new ArrayList());
                        schemMap.get(nextDir).add(build);
                    }
                } else
                {
                	if(printDebug)
                    AlchemicalWizardry.logger.info("This ISN'T valid!");
                }
            }
        }

        if (schemMap.keySet().isEmpty())
        {
            return 0;
        }

        ForgeDirection chosenDirection = (ForgeDirection) schemMap.keySet().toArray()[new Random().nextInt(schemMap.keySet().size())];
        DemonBuilding build = schemMap.get(chosenDirection).get(new Random().nextInt(schemMap.get(chosenDirection).size()));

        Int3 offsetSpace = build.getGridOffsetFromRoad(chosenDirection, yLevel);
        int xOff = offsetSpace.xCoord;
        int zOff = offsetSpace.zCoord;

        BuildingSite plan = new BuildingSite(build, xCoord + (x + xOff) * 5, yLevel, zCoord + (z + zOff) * 5, chosenDirection.getOpposite());

        if (!plan.isLoaded(worldObj))
        {
            waitingForChunks = true;
            return 0;
        }

        Int3 refusal = plan.findRefusal(this, worldObj);

        if (refusal != null)
        {
            int cellX = MathHelper.floor_double((refusal.xCoord - xCoord + 2) / 5.0);
            int cellZ = MathHelper.floor_double((refusal.zCoord - zCoord + 2) / 5.0);

            if (this.getGridSpace(cellX, cellZ).isEmpty())
            {
                this.setGridSpace(cellX, cellZ, new GridSpace(GridSpace.BLOCKED, -1));
            } else
            {
                build.setAllGridSpaces(x + xOff, z + zOff, -1, chosenDirection.getOpposite(), GridSpace.BLOCKED, grid);
                this.loadGSH(grid);
            }

            return 0;
        }

        build.setAllGridSpaces(x + xOff, z + zOff, yLevel, chosenDirection.getOpposite(), GridSpace.HOUSE, grid);
        this.loadGSH(grid);

        plan.doorPath = new DemonVillagePath(xCoord + (x) * 5, yLevel, zCoord + (z) * 5, chosenDirection, 2);
        this.site = plan;

        return build.getNumberOfGridSpaces();
    }

    public int findNearestRoadYLevel(int xCoord, int zCoord, int maxDistance)
    {
        for (int l = 1; l <= maxDistance; l++)
        {
            for (int i = -l; i <= l; i++)
            {
                for (int j = -l; j <= l; j++)
                {
                    if (Math.abs(i) != l && Math.abs(j) != l)
                    {
                        continue;
                    }

                    if (this.getGridSpace(xCoord + i, zCoord + j).isRoadSegment())
                    {
                        return this.getGridSpace(xCoord + i, zCoord + j).getYLevel();
                    }
                }
            }
        }

        return -1;
    }

    public int placeMaterialOnNextAvailable()
    {
        return 0;
    }

    public int getRoadRadius()
    {
        return 1;
    }

    public Block getRoadBlock()
    {
    	switch(this.tier)
    	{
    	case 0:
    		return rand.nextFloat() < 0.6 ? Blocks.cobblestone : Blocks.mossy_cobblestone;
    	case 1:
    		return Blocks.stonebrick;
    	default:
    		return Blocks.nether_brick;
    	}
    }

    public int getRoadMeta()
    {
    	switch(this.tier)
    	{
    	case 1:
    		return rand.nextFloat() < 0.6 ? 1 : 0;
    	}
        return 0;
    }

    public int getRoadStepClearance()
    {
        return 10;
    }

    public int getRoadSpacer()
    {
        return 1;
    }

    public GridSpaceHolder createGSH()
    {
        GridSpaceHolder grid = new GridSpaceHolder();
        grid.area = this.area;
        grid.negXRadius = this.negXRadius;
        grid.negZRadius = this.negZRadius;
        grid.posXRadius = this.posXRadius;
        grid.posZRadius = this.posZRadius;
        grid.limit = limit;

        return grid;
    }

    public void loadGSH(GridSpaceHolder grid)
    {
        this.area = grid.area;
        this.negXRadius = grid.negXRadius;
        this.negZRadius = grid.negZRadius;
        this.posXRadius = grid.posXRadius;
        this.posZRadius = grid.posZRadius;
    }

    public static void loadBuildingList()
    {
        String folder = "config/BloodMagic/schematics";
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        File[] files = new File(folder).listFiles();

        if (files == null)
        {
            AlchemicalWizardry.logger.error("No demon village schematics: " + folder + " is not a readable folder");
            return;
        }

        Arrays.sort(files);

        for (File f : files)
        {
            if (!f.getName().endsWith(".json"))
            {
                continue;
            }

            try
            {
                BufferedReader br = new BufferedReader(new FileReader(f));

                try
                {
                    BuildingSchematic schema = gson.fromJson(br, BuildingSchematic.class);
                    TEDemonPortal.buildingList.add(new DemonBuilding(schema, f.getName()));
                } finally
                {
                    br.close();
                }
            } catch (IOException e)
            {
                AlchemicalWizardry.logger.error("Cannot read the demon village schematic " + f.getName(), e);
            } catch (RuntimeException e)
            {
                AlchemicalWizardry.logger.error("Broken demon village schematic " + f.getName() + ", delete the folder to get the default ones back", e);
            }
        }
    }

    public void addToPoints(int addition)
    {
        this.demonHouseCooldown += addition;
    }

	public void notifyPortalOfBreak() 
	{
		this.updateHoard();
		
		for(IHoardDemon demon : hoardList)
		{
			if(demon instanceof Entity)
			{
				((Entity) demon).setDead();
			}
		}
	}
}
