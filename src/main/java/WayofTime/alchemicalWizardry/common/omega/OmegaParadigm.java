package WayofTime.alchemicalWizardry.common.omega;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.ModItems;
import WayofTime.alchemicalWizardry.api.alchemy.energy.Reagent;
import WayofTime.alchemicalWizardry.common.items.armour.OmegaArmour;

public class OmegaParadigm 
{
	public OmegaArmour helmet;
	public OmegaArmour chestPiece;
	public OmegaArmour leggings;
	public OmegaArmour boots;
	
	public ReagentRegenConfiguration config;
	
	public OmegaParadigm(Reagent reagent, OmegaArmour helmet, OmegaArmour chestPiece, OmegaArmour leggings, OmegaArmour boots, ReagentRegenConfiguration config)
	{
		this.helmet = helmet;
		this.chestPiece = chestPiece;
		this.leggings = leggings;
		this.boots = boots;
		
		this.helmet.setParadigm(this);
		this.chestPiece.setParadigm(this);
		this.leggings.setParadigm(this);
		this.boots.setParadigm(this);
		this.helmet.setReagent(reagent);
		this.chestPiece.setReagent(reagent);
		this.leggings.setReagent(reagent);
		this.boots.setReagent(reagent);
		
		this.config = config;
	}
	
	/** All four worn pieces are Bound or Omega ones, so the ritual can work with them. */
	public static boolean isPlayerWearingBoundSet(EntityPlayer player)
	{
		ItemStack[] armours = player.inventory.armorInventory;
		Item[] bound = new Item[]{ModItems.boundBoots, ModItems.boundLeggings, ModItems.boundPlate, ModItems.boundHelmet};
		
		for(int i=0; i<4; i++)
		{
			if(armours[i] == null || armours[i].getItem() != bound[i] && !(isOmega(armours[i]) && ((OmegaArmour)armours[i].getItem()).armorType == 3 - i))
			{
				return false;
			}
		}
		return true;
	}
	
	/**
	 * Makes the worn set this Omega set. Bound pieces and pieces of another element are transformed, pieces of this element stay as they are,
	 * so standing in the ritual with the full set only fills its charge. Returns false if there is nothing to do.
	 */
	public boolean convertPlayerArmour(EntityPlayer player, int x, int y, int z, int stability, int affinity, int enchantability, int enchantmentLevel)
	{
		if(!isPlayerWearingBoundSet(player))
		{
			return false;
		}
		
		ItemStack[] armours = player.inventory.armorInventory;
		OmegaArmour[] omega = new OmegaArmour[]{boots, leggings, chestPiece, helmet};
		long worldSeed = player.worldObj.getSeed();
		Random rand = new Random(worldSeed + stability * (affinity + 7) * 94 + 84321*x - 17423*y + 76*z - 1623451*enchantability + 2 * enchantmentLevel);
		
		float factor = 1 + (float)Math.sqrt(stability / 700f);
		boolean changed = false;
		
		for(int i=3; i>=0; i--)
		{
			changed |= armours[i].getItem() != omega[i] || OmegaArmour.getChargeFactor(armours[i]) < factor || OmegaArmour.getCharge(armours[i]) < OmegaArmour.getMaxCharge(armours[i]);
			
			if(armours[i].getItem() != omega[i])
			{
				boolean flies = OmegaArmour.hasFlight(armours[i]);
				ItemStack boundStack = armours[i].getItem() instanceof OmegaArmour ? ((OmegaArmour)armours[i].getItem()).getBoundStack(armours[i]) : armours[i];
				armours[i] = omega[i].getSubstituteStack(boundStack, stability, affinity, enchantability, enchantmentLevel, rand);
				OmegaArmour.setChargeFactor(armours[i], factor);
				if(flies)
				{
					OmegaArmour.setFlight(armours[i]);
				}
			}
			OmegaArmour.setChargeFactor(armours[i], Math.max(factor, OmegaArmour.getChargeFactor(armours[i])));
			OmegaArmour.setCharge(armours[i], OmegaArmour.getMaxCharge(armours[i]));
		}
		return changed;
	}
	
	/** Lets the worn set fly from now on. Returns false if it does already. */
	public boolean grantFlight(EntityPlayer player)
	{
		ItemStack chest = player.inventory.armorInventory[2];
		if(!this.isPlayerWearingFullSet(player) || OmegaArmour.hasFlight(chest))
		{
			return false;
		}
		OmegaArmour.setFlight(chest);
		return true;
	}
	
	public ReagentRegenConfiguration getRegenConfig(EntityPlayer player)
	{
		return this.config;
	}
	
	public int getMaxAdditionalHealth()
	{
		return 20;
	}
	
	public boolean setOmegaStalling(EntityPlayer player, int duration)
	{
		ItemStack[] armours = player.inventory.armorInventory;
		
		ItemStack chestStack = armours[2];
		
		if(chestStack != null && chestStack.getItem() == this.chestPiece)
		{
			((OmegaArmour)chestStack.getItem()).setOmegaStallingDuration(chestStack, duration);
			return true;
		}
		
		return false;
	}
	
	public float getCostPerTickOfUse(EntityPlayer player)
	{
		return 1;
	}
	
	/** The Duet of the Fused Souls: the armour is charged even in a fight. */
	public boolean isStalled(EntityPlayer player)
	{
		ItemStack[] armours = player.inventory.armorInventory;
		
		ItemStack chestStack = armours[2];
		
		if(chestStack != null && chestStack.getItem() == this.chestPiece)
		{
			return ((OmegaArmour)chestStack.getItem()).hasOmegaStalling(chestStack);
		}
		return false;
	}
	
	public boolean isPlayerWearingFullSet(EntityPlayer player)
	{
		ItemStack[] armours = player.inventory.armorInventory;
		
		ItemStack helmetStack = armours[3];
		ItemStack chestStack = armours[2];
		ItemStack leggingsStack = armours[1];
		ItemStack bootsStack = armours[0];
		
		return helmetStack != null && helmetStack.getItem() == helmet && chestStack != null && chestStack.getItem() == chestPiece && leggingsStack != null && leggingsStack.getItem() == leggings && bootsStack != null && bootsStack.getItem() == boots;
	}
	
	/** The charge of all worn Omega pieces. */
	public static float getCharge(EntityPlayer player)
	{
		float charge = 0;
		for(ItemStack stack : player.inventory.armorInventory)
		{
			charge += isOmega(stack) ? OmegaArmour.getCharge(stack) : 0;
		}
		return charge;
	}
	
	public static float getMaxCharge(EntityPlayer player)
	{
		float charge = 0;
		for(ItemStack stack : player.inventory.armorInventory)
		{
			charge += isOmega(stack) ? OmegaArmour.getMaxCharge(stack) : 0;
		}
		return charge;
	}
	
	/** Takes the same part of the charge from every worn piece. Returns how much was there to take. */
	public static float drainCharge(EntityPlayer player, float amount)
	{
		float total = getCharge(player);
		float part = total <= 0 ? 0 : Math.min(1, amount / total);
		if(part <= 0)
		{
			return 0;
		}
		for(ItemStack stack : player.inventory.armorInventory)
		{
			if(isOmega(stack))
			{
				OmegaArmour.setCharge(stack, part >= 1 ? 0 : OmegaArmour.getCharge(stack) * (1 - part));
			}
		}
		return Math.min(amount, total);
	}
	
	private static boolean isOmega(ItemStack stack)
	{
		return stack != null && stack.getItem() instanceof OmegaArmour;
	}
	
	/** Called every tick while the full set is worn. */
	public void onUpdate(World world, EntityPlayer player, ItemStack stack)
	{
		
	}
	
	/** The key of the armour. The charge is taken only if the ability has done something. */
	public final void useKey(EntityPlayer player, ItemStack stack)
	{
		if(!player.worldObj.isRemote && getCharge(player) > AlchemicalWizardry.omegaKeyCharge && this.onOmegaKeyPressed(player, stack))
		{
			drainCharge(player, AlchemicalWizardry.omegaKeyCharge);
		}
	}
	
	/** The ability of this element. Returns false if there was nothing to do. */
	protected boolean onOmegaKeyPressed(EntityPlayer player, ItemStack stack)
	{
		return false;
	}
	
	/** Hostile mobs and players around whom the wearer may harm. */
	protected static List<EntityLivingBase> getEnemies(EntityPlayer player, double radius)
	{
		List<EntityLivingBase> enemies = new ArrayList<EntityLivingBase>();
		for(Object entity : player.worldObj.getEntitiesWithinAABBExcludingEntity(player, player.boundingBox.expand(radius, radius, radius)))
		{
			if((entity instanceof IMob || entity instanceof EntityPlayer) && entity instanceof EntityLivingBase && ((EntityLivingBase)entity).isEntityAlive() && ClaimGuard.canHarm(player, (EntityLivingBase)entity))
			{
				enemies.add((EntityLivingBase)entity);
			}
		}
		return enemies;
	}
	
	public boolean getBlockEffectWhileInside(Entity entity, int x, int y, int z)
	{
		return false;
	}

	public boolean onHPBarDepleted(EntityPlayer player, ItemStack stack)
	{
		return false;
	}
	
	/**
	 * 
	 * @param stack
	 * @param player
	 * @param entity
	 * @return False if it does not do damage
	 */
	public boolean onBoundSwordLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity)
	{
		return true;
	}
	
	public void onEmptyHandEntityInteract(EntityPlayer player, Entity entity)
	{
		
	}
	
	public void onBoundSwordInteractWithEntity(EntityPlayer player, Entity entity)
	{
		
	}
}
