package WayofTime.alchemicalWizardry.common.omega;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraft.util.Vec3;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentRegistry;
import WayofTime.alchemicalWizardry.common.items.armour.OmegaArmour;

public class OmegaParadigmWind extends OmegaParadigm
{
	private static final double DASH_SPEED = 2;
	
	public OmegaParadigmWind(OmegaArmour helmet, OmegaArmour chestPiece, OmegaArmour leggings, OmegaArmour boots) 
	{
		super(ReagentRegistry.aetherReagent,  helmet, chestPiece, leggings, boots, new ReagentRegenConfiguration(50, 1, 1));
	}
	
	@Override
	public float getCostPerTickOfUse(EntityPlayer player)
	{
		if(player.isAirBorne)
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
		if(world.getTotalWorldTime() % 100 == 0 && !world.isRemote && player.posY > 128 && player.getHealth() < player.getMaxHealth())
		{
			player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, player.posY > 128 + 64 ? 1 : 0, true));
		}
		
		player.fallDistance = 0;
	}
	
	@Override
	public boolean getBlockEffectWhileInside(Entity entity, int x, int y, int z)
	{
		return true;
	}
	
	/** A dash along the look. */
	@Override
	protected boolean onOmegaKeyPressed(EntityPlayer player, ItemStack stack)
	{
		Vec3 look = player.getLookVec();
		SpellHelper.setPlayerSpeedFromServer(player, look.xCoord * DASH_SPEED, Math.max(0.3, look.yCoord * DASH_SPEED), look.zCoord * DASH_SPEED);
		SpellHelper.showParticles(player.worldObj, "cloud", player.posX, player.posY + 1, player.posZ, 20, 0.4, 0.05);
		return true;
	}
}
