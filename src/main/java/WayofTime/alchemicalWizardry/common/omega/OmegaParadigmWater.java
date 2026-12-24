package WayofTime.alchemicalWizardry.common.omega;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentRegistry;
import WayofTime.alchemicalWizardry.common.items.armour.OmegaArmour;
import WayofTime.alchemicalWizardry.common.tileEntity.TEMimicBlock;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.api.spell.APISpellHelper;

public class OmegaParadigmWater extends OmegaParadigm
{
	public OmegaParadigmWater(OmegaArmour helmet, OmegaArmour chestPiece, OmegaArmour leggings, OmegaArmour boots) 
	{
		super(ReagentRegistry.aquasalusReagent,  helmet, chestPiece, leggings, boots, new ReagentRegenConfiguration(50, 1, 10));
	}
	
	@Override
	public float getCostPerTickOfUse(EntityPlayer player)
	{
		if(player.isInWater())
		{
			return 0.5f;
		}else
		{
			return 1;
		}
	}
	
	@Override
	public void onUpdate(World world, EntityPlayer player, ItemStack stack)
	{
		player.addPotionEffect(new PotionEffect(Potion.waterBreathing.id, 3, 0, true));
		player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionAmphibian.id, 3, 0, true));
		
		if(world.getTotalWorldTime() % 100 == 0 && !world.isRemote)
		{
			if(player.isInWater() && player.getHealth() < player.getMaxHealth())
			{
				player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 0, true));
			}
		}
	}
	
	@Override
	public boolean getBlockEffectWhileInside(Entity entity, int x, int y, int z)
	{
		if(entity instanceof EntityLivingBase)
		{
			((EntityLivingBase) entity).addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionDrowning.id, 100, 1, true));
		}
		return true;
	}
	
	@Override
	public void onOmegaKeyPressed(EntityPlayer player, ItemStack stack)
	{
		World world = player.worldObj;
		float charge = APISpellHelper.getPlayerCurrentReagentAmount(player);
		
		if(world.isRemote || charge <= AlchemicalWizardry.omegaWaterKeyCost)
		{
			return;
		}
		
		int x = (int) Math.round(player.posX);
		int y = (int) Math.round(player.posY);
		int z = (int) Math.round(player.posZ);

		int range = 3;
		int refused = 0;
		boolean placed = false;
		
		for(int i=-range; i<=range; i++)
		{
			for(int j=-range; j<=range; j++)
			{
				for(int k=-range; k<=range; k++)
				{
					TileEntity tile = world.getTileEntity(x+i, y+j, z+k);
					if(tile instanceof TEMimicBlock)
					{
						//Water of another player goes away in its own time
						if(!player.getCommandSenderName().equals(((TEMimicBlock)tile).owner))
						{
							continue;
						}
					}else if(!world.isAirBlock(x+i, y+j, z+k))
					{
						continue;
					}else if(refused >= 10)
					{
						//Deep in a foreign claim, no need to ask about the rest
						continue;
					}else if(!ClaimGuard.canTouch(player, world, x+i, y+j, z+k))
					{
						refused++;
						continue;
					}
					
					TEMimicBlock.createMimicBlockAtLocation(world, x+i, y+j, z+k, 300, Blocks.water, 0, ReagentRegistry.aquasalusReagent);
					tile = world.getTileEntity(x+i, y+j, z+k);
					if(tile instanceof TEMimicBlock)
					{
						((TEMimicBlock)tile).owner = player.getCommandSenderName();
						placed = true;
					}
				}
			}
		}
		
		if(placed)
		{
			APISpellHelper.setPlayerCurrentReagentAmount(player, charge - AlchemicalWizardry.omegaWaterKeyCost);
		}
	}
}
