package WayofTime.alchemicalWizardry.common.rituals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import WayofTime.alchemicalWizardry.common.items.BoundToolUpgrade;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.api.alchemy.energy.IReagentHandler;
import WayofTime.alchemicalWizardry.api.alchemy.energy.Reagent;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentContainerInfo;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentStack;
import WayofTime.alchemicalWizardry.api.rituals.IMasterRitualStone;
import WayofTime.alchemicalWizardry.api.rituals.RitualComponent;
import WayofTime.alchemicalWizardry.api.rituals.RitualEffect;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.spell.APISpellHelper;
import WayofTime.alchemicalWizardry.common.omega.OmegaParadigm;
import WayofTime.alchemicalWizardry.common.omega.OmegaRegistry;
import WayofTime.alchemicalWizardry.common.omega.OmegaStructureHandler;
import WayofTime.alchemicalWizardry.common.omega.OmegaStructureParameters;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;

public class RitualEffectOmegaTest extends RitualEffect
{
	public static final int drainTotal = 32 * 1000;
	
    @Override
    public void performEffect(IMasterRitualStone ritualStone)
    {
        World world = ritualStone.getWorld();
        int x = ritualStone.getXCoord();
        int y = ritualStone.getYCoord();
        int z = ritualStone.getZCoord();

        if (world.getTotalWorldTime() % 200 != 0)
        {
            return;
        }

        OmegaStructureParameters param = OmegaStructureHandler.getStructureStabilityFactor(world, x, y, z, 5, new Int3(0,1,0));
        Reagent reagent = param.stability <= 0 ? null : this.findReagent(world, x, y, z);
        if(reagent == null)
        {
            return;
        }

        double range = 0.5;
        List<EntityPlayer> playerList = SpellHelper.getPlayersInRange(world, x + 0.5, y + 1.5, z + 0.5, range, range);
        for(EntityPlayer player : playerList)
        {
            //One start serves both the tool in the hand and the armour
            boolean toolChanged = this.upgradeTool(player, reagent);
            boolean armourChanged = this.changeArmour(ritualStone, player, reagent, param);

            if(toolChanged || armourChanged)
            {
                this.drainJars(world, x, y, z, reagent);
                ritualStone.setActive(false);
                return;
            }
        }
    }

    /** Gives the bound tool in the hand the upgrade of this reagent. */
    private boolean upgradeTool(EntityPlayer player, Reagent reagent)
    {
        ItemStack held = player.getHeldItem();
        BoundToolUpgrade upgrade = BoundToolUpgrade.forReagent(reagent);
        return upgrade != null && BoundToolUpgrade.isBoundTool(held) && upgrade.install(held);
    }

    /** Making a set or changing its element costs extra LP, charging a finished one or giving it the flight does not. */
    private boolean changeArmour(IMasterRitualStone ritualStone, EntityPlayer player, Reagent reagent, OmegaStructureParameters param)
    {
        OmegaParadigm paradigm = OmegaRegistry.getParadigmForReagent(reagent);
        if(paradigm == null || !OmegaParadigm.isPlayerWearingBoundSet(player))
        {
            return false;
        }

        String owner = ritualStone.getOwner();
        int cost = paradigm.isPlayerWearingFullSet(player) ? 0 : AlchemicalWizardry.ritualCostSymmetry[2];
        if(SoulNetworkHandler.getCurrentEssence(owner) < cost)
        {
            player.addChatMessage(new ChatComponentTranslation("message.omegaarmour.nolp", cost));
            return false;
        }

        boolean changed = paradigm.convertPlayerArmour(player, ritualStone.getXCoord(), ritualStone.getYCoord(), ritualStone.getZCoord(), param.stability, 0, param.enchantability, param.enchantmentLevel);
        if(param.stabilityGlyphs >= AlchemicalWizardry.omegaFlightGlyphs)
        {
            changed |= paradigm.grantFlight(player);
        }
        if(changed)
        {
            SoulNetworkHandler.syphonFromNetwork(owner, cost);
            APISpellHelper.setCurrentAdditionalMaxHP(player, paradigm.getMaxAdditionalHealth());
        }
        return changed;
    }

    /** The reagent of which the four jars together have enough. */
    private Reagent findReagent(World world, int x, int y, int z)
    {
        Map<Reagent, Integer> amounts = new HashMap<Reagent, Integer>();
        for(int i = 0; i < 4; i++)
        {
            IReagentHandler jar = this.getJar(world, x, y, z, i);
            ReagentContainerInfo[] tanks = jar == null ? null : jar.getContainerInfo(ForgeDirection.UP);
            if(tanks == null)
            {
                continue;
            }

            for(ReagentContainerInfo tank : tanks)
            {
                if(tank.reagent == null)
                {
                    continue;
                }
                Integer known = amounts.get(tank.reagent.reagent);
                int amount = tank.reagent.amount + (known == null ? 0 : known);
                amounts.put(tank.reagent.reagent, amount);
                if(amount >= drainTotal)
                {
                    return tank.reagent.reagent;
                }
            }
        }
        return null;
    }

    private void drainJars(World world, int x, int y, int z, Reagent reagent)
    {
        int left = drainTotal;
        for(int i = 0; i < 4 && left > 0; i++)
        {
            IReagentHandler jar = this.getJar(world, x, y, z, i);
            ReagentStack drained = jar == null ? null : jar.drain(ForgeDirection.UP, new ReagentStack(reagent, left), true);
            if(drained != null)
            {
                Int3 at = this.getJarLocation(i);
                left -= drained.amount;
                world.markBlockForUpdate(x + at.xCoord, y + at.yCoord, z + at.zCoord);
                RitualAccess.showLightning(world, x + at.xCoord, y + at.yCoord, z + at.zCoord);
            }
        }
    }

    private IReagentHandler getJar(World world, int x, int y, int z, int i)
    {
        Int3 at = this.getJarLocation(i);
        TileEntity tile = world.getTileEntity(x + at.xCoord, y + at.yCoord, z + at.zCoord);
        return tile instanceof IReagentHandler ? (IReagentHandler) tile : null;
    }

    @Override
    public int getCostPerRefresh()
    {
        return AlchemicalWizardry.ritualCostSymmetry[1];
    }

    @Override
    public List<RitualComponent> getRitualComponentList()
    {
        ArrayList<RitualComponent> omegaRitual = new ArrayList();
        this.addCornerRunes(omegaRitual, 1, 0, RitualComponent.DUSK);
        this.addCornerRunes(omegaRitual, 2, 0, RitualComponent.DUSK);
        this.addCornerRunes(omegaRitual, 3, 0, RitualComponent.BLANK);
        this.addCornerRunes(omegaRitual, 4, 0, RitualComponent.DUSK);
        this.addCornerRunes(omegaRitual, 5, 0, RitualComponent.BLANK);
        this.addParallelRunes(omegaRitual, 1, 0, RitualComponent.DAWN);
        this.addParallelRunes(omegaRitual, 2, 0, RitualComponent.BLANK);
        this.addParallelRunes(omegaRitual, 4, 0, RitualComponent.BLANK);
        this.addParallelRunes(omegaRitual, 5, 0, RitualComponent.DAWN);
        this.addOffsetRunes(omegaRitual, 1, 3, 0, RitualComponent.DUSK);
        this.addOffsetRunes(omegaRitual, 1, 5, 0, RitualComponent.DUSK);

        for(int i=2; i<=4; i++)
        {
        	omegaRitual.add(new RitualComponent(-5, 0, i, RitualComponent.WATER));
        	omegaRitual.add(new RitualComponent(-5, 0, -i, RitualComponent.WATER));
        	omegaRitual.add(new RitualComponent(5, 0, i, RitualComponent.FIRE));
        	omegaRitual.add(new RitualComponent(5, 0, -i, RitualComponent.FIRE));
        	omegaRitual.add(new RitualComponent(i, 0, -5, RitualComponent.EARTH));
        	omegaRitual.add(new RitualComponent(-i, 0, -5, RitualComponent.EARTH));
        	omegaRitual.add(new RitualComponent(i, 0, 5, RitualComponent.AIR));
        	omegaRitual.add(new RitualComponent(-i, 0, 5, RitualComponent.AIR));
        }
        
        for(int i=2; i<=3; i++)
        {
        	omegaRitual.add(new RitualComponent(4, 0, i, RitualComponent.WATER));
        	omegaRitual.add(new RitualComponent(4, 0, -i, RitualComponent.WATER));
        	omegaRitual.add(new RitualComponent(-4, 0, i, RitualComponent.FIRE));
        	omegaRitual.add(new RitualComponent(-4, 0, -i, RitualComponent.FIRE));
        	omegaRitual.add(new RitualComponent(i, 0, 4, RitualComponent.EARTH));
        	omegaRitual.add(new RitualComponent(-i, 0, 4, RitualComponent.EARTH));
        	omegaRitual.add(new RitualComponent(i, 0, -4, RitualComponent.AIR));
        	omegaRitual.add(new RitualComponent(-i, 0, -4, RitualComponent.AIR));
        }
        
        omegaRitual.add(new RitualComponent(-2, 0, 1, RitualComponent.AIR));
        omegaRitual.add(new RitualComponent(-2, 0, -1, RitualComponent.AIR));
        omegaRitual.add(new RitualComponent(-4, 0, 1, RitualComponent.AIR));
        omegaRitual.add(new RitualComponent(-4, 0, -1, RitualComponent.AIR));
        omegaRitual.add(new RitualComponent(2, 0, 1, RitualComponent.EARTH));
        omegaRitual.add(new RitualComponent(2, 0, -1, RitualComponent.EARTH));
        omegaRitual.add(new RitualComponent(4, 0, 1, RitualComponent.EARTH));
        omegaRitual.add(new RitualComponent(4, 0, -1, RitualComponent.EARTH));
        omegaRitual.add(new RitualComponent(1, 0, 2, RitualComponent.FIRE));
        omegaRitual.add(new RitualComponent(-1, 0, 2, RitualComponent.FIRE));
        omegaRitual.add(new RitualComponent(1, 0, 4, RitualComponent.FIRE));
        omegaRitual.add(new RitualComponent(-1, 0, 4, RitualComponent.FIRE));
        omegaRitual.add(new RitualComponent(1, 0, -2, RitualComponent.WATER));
        omegaRitual.add(new RitualComponent(-1, 0, -2, RitualComponent.WATER));
        omegaRitual.add(new RitualComponent(1, 0, -4, RitualComponent.WATER));
        omegaRitual.add(new RitualComponent(-1, 0, -4, RitualComponent.WATER));
        
        omegaRitual.add(new RitualComponent(-3, 0, 2, RitualComponent.FIRE));
        omegaRitual.add(new RitualComponent(-3, 0, -2, RitualComponent.FIRE));
        omegaRitual.add(new RitualComponent(3, 0, 2, RitualComponent.WATER));
        omegaRitual.add(new RitualComponent(3, 0, -2, RitualComponent.WATER));
        omegaRitual.add(new RitualComponent(-2, 0, -3, RitualComponent.AIR));
        omegaRitual.add(new RitualComponent(2, 0, -3, RitualComponent.AIR));
        omegaRitual.add(new RitualComponent(-2, 0, 3, RitualComponent.EARTH));
        omegaRitual.add(new RitualComponent(2, 0, 3, RitualComponent.EARTH));
        
        return omegaRitual;
    }
    
    public Int3 getJarLocation(int i)
    {
    	switch(i)
    	{
    	case 0:
    		return new Int3(-3,0,0);
    	case 1:
    		return new Int3(3,0,0);
    	case 2:
    		return new Int3(0,0,-3);
    	case 3:
    		return new Int3(0,0,3);
    	default:
    		return new Int3(0,0,0);
    	}
    }
}
