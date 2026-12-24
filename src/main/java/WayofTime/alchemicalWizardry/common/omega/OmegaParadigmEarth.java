package WayofTime.alchemicalWizardry.common.omega;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraft.entity.EntityLivingBase;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentRegistry;
import WayofTime.alchemicalWizardry.common.items.armour.OmegaArmour;

public class OmegaParadigmEarth extends OmegaParadigm
{
	public OmegaParadigmEarth(OmegaArmour helmet, OmegaArmour chestPiece, OmegaArmour leggings, OmegaArmour boots) 
	{
		super(ReagentRegistry.terraeReagent,  helmet, chestPiece, leggings, boots, new ReagentRegenConfiguration(50, 1, 1));
	}
	
	@Override
	public float getCostPerTickOfUse(EntityPlayer player)
	{
//		if(player.isBurning())
//		{
//			return 0.5f;
//		}
		return 1;
	}
	
	@Override
	public void onUpdate(World world, EntityPlayer player, ItemStack stack)
	{
		if(world.getTotalWorldTime() % 100 == 0 && !world.isRemote)
		{
			if(player.posY < 50 && player.getHealth() < player.getMaxHealth())
			{
				player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 0, true));
			}
		}
		
		if(player.posY > 100)
		{
			player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionHeavyHeart.id, 200, 0, true));
		}
	}
	
	@Override
	public boolean getBlockEffectWhileInside(Entity entity, int x, int y, int z)
	{
		return true;
	}
	
	/** Five seconds of protection for the wearer, the enemies around are slowed down. */
	@Override
	protected boolean onOmegaKeyPressed(EntityPlayer player, ItemStack stack)
	{
		player.addPotionEffect(new PotionEffect(Potion.resistance.id, 100, 2, true));
		for(EntityLivingBase enemy : getEnemies(player, 5))
		{
			enemy.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, enemy instanceof EntityPlayer ? 0 : 2));
		}
		return true;
	}
}
