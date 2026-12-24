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
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;

public class OmegaParadigmWater extends OmegaParadigm
{
	public OmegaParadigmWater(OmegaArmour helmet, OmegaArmour chestPiece, OmegaArmour leggings, OmegaArmour boots) 
	{
		super(ReagentRegistry.aquasalusReagent,  helmet, chestPiece, leggings, boots, new ReagentRegenConfiguration(50, 1, 1));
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
		
		if(world.isRemote || getCharge(player) <= AlchemicalWizardry.omegaWaterKeyCharge)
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
					if(refused >= 10 || !isFree(world, player, x+i, y+j, z+k))
					{
						//After ten refusals it is deep in a foreign claim, no need to ask about the rest
						continue;
					}
					if(!ClaimGuard.canTouch(player, world, x+i, y+j, z+k))
					{
						refused++;
						continue;
					}
					placed |= placeWater(world, player, x+i, y+j, z+k);
				}
			}
		}
		
		if(placed)
		{
			drainCharge(player, AlchemicalWizardry.omegaWaterKeyCharge);
		}
	}

	/** Air or the player's own water. Water of another player goes away in its own time. */
	private static boolean isFree(World world, EntityPlayer player, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TEMimicBlock ? player.getCommandSenderName().equals(((TEMimicBlock) tile).owner) : world.isAirBlock(x, y, z);
	}

	private static boolean placeWater(World world, EntityPlayer player, int x, int y, int z)
	{
		TEMimicBlock.createMimicBlockAtLocation(world, x, y, z, 300, Blocks.water, 0, ReagentRegistry.aquasalusReagent);
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!(tile instanceof TEMimicBlock))
		{
			return false;
		}
		((TEMimicBlock) tile).owner = player.getCommandSenderName();
		return true;
	}
}
