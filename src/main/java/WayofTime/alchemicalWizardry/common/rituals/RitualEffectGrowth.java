package WayofTime.alchemicalWizardry.common.rituals;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentRegistry;
import WayofTime.alchemicalWizardry.api.rituals.IMasterRitualStone;
import WayofTime.alchemicalWizardry.api.rituals.RitualArea;
import WayofTime.alchemicalWizardry.api.rituals.RitualComponent;
import WayofTime.alchemicalWizardry.api.rituals.RitualEffect;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraft.block.IGrowable;

import java.util.ArrayList;
import java.util.List;

public class RitualEffectGrowth extends RitualEffect
{
    private static final int aquasalusDrain = 10;
    private static final int terraeDrain = 20;
    private static final int orbisTerraeDrain = 20;
    private static final int virtusDrain = 10;

    @Override
    public void performEffect(IMasterRitualStone ritualStone)
    {
        String owner = ritualStone.getOwner();

        int currentEssence = SoulNetworkHandler.getCurrentEssence(owner);
        World world = ritualStone.getWorld();
        int x = ritualStone.getXCoord();
        int y = ritualStone.getYCoord();
        int z = ritualStone.getZCoord();

        if (currentEssence < this.getCostPerRefresh() * 9)
        {
            SoulNetworkHandler.causeNauseaToPlayer(owner);
        } else
        {
            boolean hasTerrae = this.canDrainReagent(ritualStone, ReagentRegistry.terraeReagent, terraeDrain, false);
            boolean hasOrbisTerrae = this.canDrainReagent(ritualStone, ReagentRegistry.orbisTerraeReagent, orbisTerraeDrain, false);
            boolean hasVirtus = this.canDrainReagent(ritualStone, ReagentRegistry.virtusReagent, virtusDrain, false);

            int speed = this.getSpeedForReagents(hasTerrae, hasOrbisTerrae);
            if (world.getTotalWorldTime() % speed != 0)
            {
                return;
            }

            EntityPlayer player = RitualAccess.owner(ritualStone);

            if (this.canDrainReagent(ritualStone, ReagentRegistry.aquasalusReagent, aquasalusDrain, false))
            {
                int hydrationRange = this.getRange(hasVirtus);
                for (int i = -hydrationRange; i <= hydrationRange; i++)
                {
                    for (int j = -hydrationRange; j <= hydrationRange; j++)
                    {
                        for (int k = -hydrationRange; k <= hydrationRange; k++) 
                        {
                            
                            if (this.canDrainReagent(ritualStone, ReagentRegistry.aquasalusReagent, aquasalusDrain, false))
                            {
                                if (RitualAccess.hydrateSoil(player, world, x + i, y + k, z + j))
                                {
                                    this.canDrainReagent(ritualStone, ReagentRegistry.aquasalusReagent, aquasalusDrain, true);
                                }
                            }
                        }
                    }
                }
            }

            int flag = 0;

            int range = this.getRange(hasVirtus);
            for (int i = -range; i <= range; i++)
            {
                for (int j = -range; j <= range; j++)
                {
                    
                    for (int k = -range; k <= range; k++) 
                    {
                        
                        Block block = world.getBlock(x + i, y + k, z + j);
    
                        if ((block instanceof IPlantable || block instanceof IGrowable) && ClaimGuard.canTouch(player, world, x + i, y + k, z + j))
                        {
                            {
                                SpellHelper.sendIndexedParticleToAllAround(world, x, y, z, 20, world.provider.dimensionId, 3, x, y, z);
                                block.updateTick(world, x + i, y + k, z + j, world.rand);
                                flag++;
                            }
                        }
                    }
                }
            }

            if (flag > 0)
            {
                if (hasTerrae)
                    this.canDrainReagent(ritualStone, ReagentRegistry.terraeReagent, terraeDrain, true);
                if (hasOrbisTerrae)
                    this.canDrainReagent(ritualStone, ReagentRegistry.orbisTerraeReagent, orbisTerraeDrain, true);
                if (hasVirtus)
                    this.canDrainReagent(ritualStone, ReagentRegistry.virtusReagent, virtusDrain, true);

                SoulNetworkHandler.syphonFromNetwork(owner, this.getCostPerRefresh() * flag);
            }
        }
    }

    @Override
    public RitualArea getArea(IMasterRitualStone ritualStone)
    {
        int range = this.getRange(this.canDrainReagent(ritualStone, ReagentRegistry.virtusReagent, virtusDrain, false));
        return RitualArea.around(ritualStone, range, range);
    }

    private int getRange(boolean hasVirtus)
    {
        return hasVirtus ? 4 : 1;
    }

    @Override
    public int getCostPerRefresh()
    {
        return AlchemicalWizardry.ritualCostGreenGrove[1];
    }

    @Override
    public List<RitualComponent> getRitualComponentList()
    {
        ArrayList<RitualComponent> growthRitual = new ArrayList();
        growthRitual.add(new RitualComponent(1, 0, 0, 1));
        growthRitual.add(new RitualComponent(-1, 0, 0, 1));
        growthRitual.add(new RitualComponent(0, 0, 1, 1));
        growthRitual.add(new RitualComponent(0, 0, -1, 1));
        growthRitual.add(new RitualComponent(-1, 0, 1, 3));
        growthRitual.add(new RitualComponent(1, 0, 1, 3));
        growthRitual.add(new RitualComponent(-1, 0, -1, 3));
        growthRitual.add(new RitualComponent(1, 0, -1, 3));
        return growthRitual;
    }

    public int getSpeedForReagents(boolean hasTerrae, boolean hasOrbisTerrae)
    {
        if (hasOrbisTerrae)
        {
            if (hasTerrae)
            {
                return 10;
            } else
            {
                return 15;
            }
        } else
        {
            if (hasTerrae)
            {
                return 20;
            } else
            {
                return 30;
            }
        }
    }
}
