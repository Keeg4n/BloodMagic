package WayofTime.alchemicalWizardry.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.ISpecialArmor.ArmorProperties;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import vazkii.botania.api.internal.IManaBurst;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.BloodMagicConfiguration;
import WayofTime.alchemicalWizardry.api.BlockStack;
import WayofTime.alchemicalWizardry.api.alchemy.energy.Reagent;
import WayofTime.alchemicalWizardry.api.event.TeleposeEvent;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.spell.APISpellHelper;
import WayofTime.alchemicalWizardry.common.achievements.ModAchievements;
import WayofTime.alchemicalWizardry.common.demonVillage.demonHoard.demon.IHoardDemon;
import WayofTime.alchemicalWizardry.common.entity.projectile.EnergyBlastProjectile;
import WayofTime.alchemicalWizardry.common.items.EnergySword;
import WayofTime.alchemicalWizardry.common.items.armour.BoundArmour;
import WayofTime.alchemicalWizardry.common.items.armour.OmegaArmour;
import WayofTime.alchemicalWizardry.common.omega.OmegaParadigm;
import WayofTime.alchemicalWizardry.common.omega.OmegaRegistry;
import WayofTime.alchemicalWizardry.common.omega.ReagentRegenConfiguration;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import WayofTime.alchemicalWizardry.common.tileEntity.TEMasterStone;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.common.protection.HarmlessEffects;
import WayofTime.alchemicalWizardry.common.items.sigil.ClaimQuestions;
import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

public class AlchemicalWizardryEventHooks
{
	public static Map<String, Boolean> playerFlightBuff = new HashMap();

	public static Map<Integer, List<CoordAndRange>> respawnMap = new HashMap();
	public static Map<Integer, List<CoordAndRange>> forceSpawnMap = new HashMap();
	public static ArrayList<BlockStack> teleposerBlacklist = new ArrayList<BlockStack>();
	
	public static Random rand = new Random();

	@SubscribeEvent
	public void onEntityInteractEvent(EntityInteractEvent event)
	{
		EntityPlayer player = event.entityPlayer;
		OmegaParadigm parad = OmegaRegistry.getOmegaParadigmOfWeilder(player);
		if(parad == null)
		{
			return;
		}
		ItemStack heldItem = player.getHeldItem();
		if(heldItem == null)
		{
			parad.onEmptyHandEntityInteract(player, event.target); 
		}else
		{
			if(heldItem.getItem() instanceof EnergySword)
			{
				parad.onBoundSwordInteractWithEntity(player, event.target);
			}
		}
	}
	
	@SubscribeEvent
	public void onAnvilUpdateEvent(AnvilUpdateEvent event)
	{
		if(event.isCancelable() && event.left != null && event.right != null && (event.left.getItem() instanceof BoundArmour || event.right.getItem() instanceof BoundArmour))
		{
			event.setCanceled(true);
		}
	}

	/**
	 * Omega Armour takes the damage while it has charge. The additional health takes the rest before the own health does. Last in the row, so the reductions of other mods are
	 * already in the amount.
	 */
	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void onLivingHurtEvent(LivingHurtEvent event)
	{
		if(!(event.entityLiving instanceof EntityPlayerMP) || event.ammount <= 0 || event.source == SoulNetworkHandler.LP_DAMAGE)
		{
			return;
		}

		EntityPlayerMP player = (EntityPlayerMP)event.entityLiving;
		OmegaParadigm paradigm = OmegaRegistry.getOmegaParadigmOfWeilder(player);

		if(paradigm == null)
		{
			return;
		}

		//On a hybrid server a hit that the region forbids still comes here first and is cancelled later
		EntityPlayer attacker = ClaimGuard.playerOf(event.source.getEntity());
		if(attacker != null && !ClaimGuard.canHarm(attacker, player))
		{
			return;
		}

		APISpellHelper.setPlayerReagentRegenCooldownTag(player, AlchemicalWizardry.omegaRegenPause);

		ItemStack chest = player.inventory.armorInventory[2];
		if(OmegaArmour.isAsleep(chest) || !paradigm.isPlayerWearingFullSet(player) || !SoulNetworkHandler.mayUse(chest, player))
		{
			return;
		}

		//Taken here and not by the wear of the armour: hybrid servers do not wear it for magic, falls and other damage that ignores armour
		if(event.source != DamageSource.outOfWorld)
		{
			event.ammount -= OmegaParadigm.drainCharge(player, event.ammount * AlchemicalWizardry.omegaDamageAbsorption);
			if(event.ammount <= 0)
			{
				return;
			}
		}

		float prevHp = APISpellHelper.getCurrentAdditionalHP(player);
		if(prevHp <= 0)
		{
			return;
		}

		//Only counted here, so on copies: the armour itself wears when the damage is really applied
		ItemStack[] armour = new ItemStack[player.inventory.armorInventory.length];
		for(int i = 0; i < armour.length; i++)
		{
			armour[i] = ItemStack.copyItemStack(player.inventory.armorInventory[i]);
		}

		float amount = ArmorProperties.ApplyArmor(player, armour, event.source, event.ammount);
		amount = SpellHelper.applyPotionDamageCalculations(player, event.source, amount);

		float absorption = player.getAbsorptionAmount();
		float healthDamage = amount - absorption;
		if(healthDamage <= 0)
		{
			return;
		}

		float hp = Math.max(prevHp - healthDamage, 0);
		if(hp > 0)
		{
			//Nothing is left for the game to apply, so the armour and the absorption hearts pay here
			ArmorProperties.ApplyArmor(player, player.inventory.armorInventory, event.source, event.ammount);
			player.setAbsorptionAmount(0);
			event.ammount = 0;
			paradigm.onHPBarDepleted(player, player.inventory.armorInventory[2]);
		}else
		{
			event.ammount = Math.max(event.ammount * (1 - prevHp / amount), 0);
		}

		APISpellHelper.setCurrentAdditionalHP(player, hp);
		NewPacketHandler.INSTANCE.sendTo(NewPacketHandler.getAddedHPPacket(hp, paradigm.getMaxAdditionalHealth()), player);
	}
	
	/**
	 * The charge of Omega Armour is spent on damage only and comes back from the network of the owner after a pause. Without the charge or the
	 * full set the armour falls asleep and stays Omega. An empty set wakes up with a tenth of the charge.
	 */
	@SubscribeEvent
	public void omegaUpdateReagentAndHpEvent(LivingUpdateEvent event)
	{
		if(!(event.entityLiving instanceof EntityPlayerMP))
		{
			return;
		}

		EntityPlayerMP player = (EntityPlayerMP)event.entityLiving;
		OmegaParadigm parad = OmegaRegistry.getOmegaParadigmOfWeilder(player);
		long time = player.worldObj.getTotalWorldTime();
		boolean paused = omegaRegenPaused(player);

		if(time % 20 == 0 && (!paused || parad != null && parad.isStalled(player)))
		{
			chargeOmegaArmour(player);
		}

		float charge = OmegaParadigm.getCharge(player);
		float maxCharge = OmegaParadigm.getMaxCharge(player);
		boolean fullSet = parad != null && parad.isPlayerWearingFullSet(player);
		boolean wasActive = player.getEntityData().getBoolean("BM:OmegaActive");
		boolean active = fullSet && charge > 0 && (wasActive || charge >= maxCharge / 10);

		for(ItemStack stack : player.inventory.armorInventory)
		{
			if(stack != null && stack.getItem() instanceof OmegaArmour)
			{
				OmegaArmour.setAsleep(stack, !active);
			}
		}

		if(!active)
		{
			if(wasActive)
			{
				player.getEntityData().setBoolean("BM:OmegaActive", false);
				APISpellHelper.setCurrentAdditionalHP(player, 0);
				NewPacketHandler.INSTANCE.sendTo(NewPacketHandler.getReagentBarPacket(null, 0, 0), player);
				NewPacketHandler.INSTANCE.sendTo(NewPacketHandler.getAddedHPPacket(0, 0), player);
				if(fullSet)
				{
					player.addChatMessage(new ChatComponentTranslation("message.omegaarmour.asleep"));
				}
			}
			return;
		}

		int maxHealth = parad.getMaxAdditionalHealth();
		float health = APISpellHelper.getCurrentAdditionalHP(player);
		float newHealth = Math.min(health, maxHealth);

		if(!paused)
		{
			ReagentRegenConfiguration config = parad.getRegenConfig(player);
			int tickRate = config.tickRate;

			if(player.isPotionActive(Potion.regeneration))
			{
				int i = player.getActivePotionEffect(Potion.regeneration).getAmplifier();
				double factor = Math.pow(1.5, i+1);
				tickRate = Math.max((int)(tickRate / factor), 1);
			}

			if(time % tickRate == 0 && newHealth < maxHealth)
			{
				float addedAmount = Math.min(Math.min(charge / config.costPerPoint, config.healPerTick), maxHealth - newHealth);
				OmegaParadigm.drainCharge(player, addedAmount * config.costPerPoint);
				newHealth += addedAmount;
			}
		}

		//A client that has just joined or changed the world knows nothing, so the bars are sent again from time to time
		boolean refresh = !wasActive || time % 100 == 0;
		if(newHealth != health || refresh)
		{
			APISpellHelper.setCurrentAdditionalHP(player, newHealth);
			APISpellHelper.setCurrentAdditionalMaxHP(player, maxHealth);
			NewPacketHandler.INSTANCE.sendTo(NewPacketHandler.getAddedHPPacket(newHealth, maxHealth), player);
		}

		charge = OmegaParadigm.getCharge(player);
		if(refresh || charge != player.getEntityData().getFloat("BM:OmegaChargeSent"))
		{
			player.getEntityData().setFloat("BM:OmegaChargeSent", charge);
			NewPacketHandler.INSTANCE.sendTo(NewPacketHandler.getReagentBarPacket(((OmegaArmour)player.inventory.armorInventory[2].getItem()).reagent, charge, maxCharge), player);
		}
		player.getEntityData().setBoolean("BM:OmegaActive", true);
	}

	/** Once a second every worn piece gets its part of the charge, as much as the network can pay for. */
	private void chargeOmegaArmour(EntityPlayer player)
	{
		for(ItemStack stack : player.inventory.armorInventory)
		{
			if(stack == null || !(stack.getItem() instanceof OmegaArmour))
			{
				continue;
			}

			float missing = OmegaArmour.getMaxCharge(stack) - OmegaArmour.getCharge(stack);
			if(missing <= 0)
			{
				continue;
			}

			SoulNetworkHandler.checkAndSetItemPlayer(stack, player);
			float added = Math.min(missing, AlchemicalWizardry.omegaChargePerSecond / 4);
			added = Math.min(added, (float)SoulNetworkHandler.getCurrentEssence(SoulNetworkHandler.getOwnerName(stack)) / AlchemicalWizardry.omegaLPPerDamage);

			if(added > 0 && SoulNetworkHandler.syphonPassively(stack, player, (int)Math.floor((double)added * AlchemicalWizardry.omegaLPPerDamage)))
			{
				OmegaArmour.setCharge(stack, OmegaArmour.getCharge(stack) + added);
			}
		}
	}

	/** Counts down the pause after a hit, faster with Soul Harden and slower with Soul Fray. */
	private boolean omegaRegenPaused(EntityPlayer player)
	{
		int cooldown = APISpellHelper.getPlayerReagentRegenCooldownTag(player);
		if(cooldown <= 0)
		{
			return false;
		}

		float extra = 0;
		if(player.isPotionActive(AlchemicalWizardry.customPotionSoulHarden))
		{
			extra += 0.25f * (1 + player.getActivePotionEffect(AlchemicalWizardry.customPotionSoulHarden).getAmplifier());
		}
		
		if(player.isPotionActive(AlchemicalWizardry.customPotionSoulFray))
		{
			extra -= 0.25f * (1 + player.getActivePotionEffect(AlchemicalWizardry.customPotionSoulFray).getAmplifier());
		}
		
		int deduction = 1 + (extra >= 0 ? (rand.nextFloat() < extra ? 1 : 0) : (rand.nextFloat() < -extra/2 ? -1 : 0));
		
		APISpellHelper.setPlayerReagentRegenCooldownTag(player, Math.max(cooldown - deduction, 0));
		return true;
	}
	
	@SubscribeEvent(priority=EventPriority.HIGHEST)
	public void onPlayerDamageEvent(LivingAttackEvent event)
	{
		if (event.source.isProjectile())
		{
			if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionProjProt) && event.isCancelable())
			{
				event.setCanceled(true);
			}
		}
	}

	@SubscribeEvent
	public void onLivingSpawnEvent(CheckSpawn event)
	{
		if (!(event.entityLiving instanceof EntityMob))
		{
			return;
		}

		String respawnRitual = "AW028SpawnWard";

		int dimension = event.world.provider.dimensionId;
		if (respawnMap.containsKey(dimension))
		{
			List<CoordAndRange> list = respawnMap.get(dimension);

			if (list != null)
			{
				for (Iterator<CoordAndRange> it = list.iterator(); it.hasNext();)
				{
					CoordAndRange coords = it.next();
					if (!event.world.blockExists(coords.xCoord, coords.yCoord, coords.zCoord))
					{
						continue;
					}
					TileEntity tile = event.world.getTileEntity(coords.xCoord, coords.yCoord, coords.zCoord);

					if (tile instanceof TEMasterStone && ((TEMasterStone) tile).isRunning && ((TEMasterStone) tile).getCurrentRitual().equals(respawnRitual))
					{
						if (event.x > coords.xCoord - coords.horizRadius && event.x < coords.xCoord + coords.horizRadius && event.z > coords.zCoord - coords.horizRadius && event.z < coords.zCoord + coords.horizRadius && event.y > coords.yCoord - coords.vertRadius && event.y < coords.yCoord + coords.vertRadius)
						{
							switch (event.getResult())
							{
								case ALLOW:
									event.setResult(Result.DEFAULT);
									break;
								case DEFAULT:
									event.setResult(Result.DENY);
									break;
								case DENY:
									break;
								default:
									break;
							}
							break;
						}
					} else
					{
						it.remove();
					}
				}
			}
		}

		if (event.entityLiving instanceof EntityCreeper)
		{
			return;
		}

		String forceSpawnRitual = "AW029VeilOfEvil";

		if (forceSpawnMap.containsKey(dimension))
		{
			List<CoordAndRange> list = forceSpawnMap.get(dimension);

			if (list != null)
			{
				for (Iterator<CoordAndRange> it = list.iterator(); it.hasNext();)
				{
					CoordAndRange coords = it.next();
					if (!event.world.blockExists(coords.xCoord, coords.yCoord, coords.zCoord))
					{
						continue;
					}
					TileEntity tile = event.world.getTileEntity(coords.xCoord, coords.yCoord, coords.zCoord);

					if (tile instanceof TEMasterStone && ((TEMasterStone) tile).isRunning && ((TEMasterStone) tile).getCurrentRitual().equals(forceSpawnRitual))
					{
						if (event.x > coords.xCoord - coords.horizRadius && event.x < coords.xCoord + coords.horizRadius && event.z > coords.zCoord - coords.horizRadius && event.z < coords.zCoord + coords.horizRadius && event.y > coords.yCoord - coords.vertRadius && event.y < coords.yCoord + coords.vertRadius)
						{
							switch (event.getResult())
							{
								case ALLOW:
									break;
								case DEFAULT:
									event.setResult(Result.ALLOW);
									break;
								case DENY:
									event.setResult(Result.DEFAULT);
									break;
								default:
									break;
							}
							break;
						}
					} else
					{
						it.remove();
					}
				}
			}
		}
	}

	@SubscribeEvent
	public void onPlayerRespawnEvent(PlayerRespawnEvent event)
	{
		if (AlchemicalWizardry.respawnWithDebuff && event.player != null)
		{
			event.player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionSoulFray.id, 20 * 60 * 5, 0));
		}
	}

	@SubscribeEvent
	public void onLivingJumpEvent(LivingJumpEvent event)
	{
//		event.entityLiving.getEntityAttribute(SharedMonsterAttributes.maxHealth).removeModifier(new AttributeModifier(new UUID(493295, 1), "HealthModifier", 2, 0));
		//event.entityLiving.getEntityAttribute(SharedMonsterAttributes.maxHealth).applyModifier(new AttributeModifier(new UUID(493295, 1), "HealthModifier", 2, 0));

		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionBoost))
		{
			int i = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionBoost).getAmplifier();
			event.entityLiving.motionY += (0.1f) * (2 + i);
		}

		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionHeavyHeart))
		{
			event.entityLiving.motionY = 0;
		}
	}

	@SubscribeEvent
	public void onEndermanTeleportEvent(EnderTeleportEvent event)
	{
		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionPlanarBinding) && event.isCancelable())
		{
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onEntityDamaged(LivingAttackEvent event)
	{
		EntityLivingBase entityAttacked = event.entityLiving;
		Entity entityAttacking = event.source.getSourceOfDamage();

		if (entityAttacked.worldObj.isRemote || !(entityAttacking instanceof EntityLivingBase) || entityAttacking == entityAttacked)
		{
			return;
		}

		boolean reflects = entityAttacked.isPotionActive(AlchemicalWizardry.customPotionReciprocation);
		boolean burns = entityAttacked.isPotionActive(AlchemicalWizardry.customPotionFlameCloak);

		//Damage that was already given back is not given back again, two such players would never stop
		if (!reflects && !burns || event.source.damageType.equals("thorns") || !mayStrikeBack(entityAttacked, entityAttacking))
		{
			return;
		}

		if (reflects)
		{
			int i = entityAttacked.getActivePotionEffect(AlchemicalWizardry.customPotionReciprocation).getAmplifier();
			entityAttacking.attackEntityFrom(new EntityDamageSource("thorns", entityAttacked).setDamageBypassesArmor(), event.ammount / 2 * (i + 1));
		}

		if (burns && !entityAttacking.isImmuneToFire() && !((EntityLivingBase) entityAttacking).isPotionActive(Potion.fireResistance))
		{
			int i = entityAttacked.getActivePotionEffect(AlchemicalWizardry.customPotionFlameCloak).getAmplifier();

			if (entityAttacking.attackEntityFrom(new EntityDamageSource("thorns", entityAttacked).setFireDamage(), 2 * i + 2))
			{
				entityAttacking.setFire(3);
			}
		}
	}

	/** The attack itself may still be refused by the region, so both sides are asked. */
	private static boolean mayStrikeBack(EntityLivingBase attacked, Entity attacking)
	{
		EntityPlayer defender = ClaimGuard.playerOf(attacked);
		EntityPlayer attacker = ClaimGuard.playerOf(attacking);
		return (attacker == null || ClaimGuard.canHarm(attacker, attacked)) && (defender == null || ClaimGuard.canHarm(defender, attacking));
	}


		
//	@SubscribeEvent
//	public void onFOVUpdate(FOVUpdateEvent event)
//	{
//		event.setResult(Result.DENY);
//	}
	//    @SubscribeEvent
	//    public void onPlayerTickEnd(PlayerTickEvent event)
	//    {
	//    	if(event.type.equals(Type.PLAYER) && event.phase.equals(TickEvent.Phase.END))
	//    	{
	//    		ObfuscationReflectionHelper.setPrivateValue(PlayerCapabilities.class, event.player.capabilities, Float.valueOf(0.1f), new String[]{"walkSpeed", "g", "field_75097_g"});
	//    	}
	//    }

	@SubscribeEvent
	public void onEntityUpdate(LivingUpdateEvent event)
	{
		EntityLivingBase entityLiving = event.entityLiving;
		double x = entityLiving.posX;
		double y = entityLiving.posY;
		double z = entityLiving.posZ;

		Vec3 blockVector = SpellHelper.getEntityBlockVector(entityLiving);
		int xPos = (int) (blockVector.xCoord);
		int yPos = (int) (blockVector.yCoord);
		int zPos = (int) (blockVector.zCoord);

		if (entityLiving instanceof EntityPlayer)
		{
			if(!entityLiving.worldObj.isRemote && entityLiving.worldObj.getTotalWorldTime() % 20 == 0)
			{				
				if(entityLiving instanceof EntityPlayerMP)
				{
					String ownerName = SoulNetworkHandler.getUsername((EntityPlayer)entityLiving);
					NewPacketHandler.INSTANCE.sendTo(NewPacketHandler.getLPPacket(SoulNetworkHandler.getCurrentEssence(ownerName), SoulNetworkHandler.getMaximumForOrbTier(SoulNetworkHandler.getCurrentMaxOrb(ownerName))), (EntityPlayerMP)entityLiving);
				}
			}
//			ObfuscationReflectionHelper.setPrivateValue(PlayerCapabilities.class, ((EntityPlayer) event.entityLiving).capabilities, 0.1F, "walkSpeed", "g", "field_75097_g");
		}

		if (entityLiving instanceof EntityPlayer && !entityLiving.isPotionActive(AlchemicalWizardry.customPotionBoost) && entityLiving.getEntityData().getBoolean("BM:HighStep"))
		{
			entityLiving.getEntityData().setBoolean("BM:HighStep", false);
			entityLiving.stepHeight = 0.5F;
		}

		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionFeatherFall))
		{
			event.entityLiving.fallDistance = 0;
		}

		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionDrowning) && ! event.entityLiving.isPotionActive(Potion.waterBreathing))
		{
			int i = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionDrowning).getAmplifier();

			int period = Math.max(1, 20 / (i + 1));

			if (event.entityLiving.worldObj.getTotalWorldTime() % period == 0)
			{
				event.entityLiving.attackEntityFrom(DamageSource.drown, 2);
				event.entityLiving.hurtResistantTime = Math.min(event.entityLiving.hurtResistantTime, period);
			}
		}

//		event.entityLiving.getEntityAttribute(SharedMonsterAttributes.movementSpeed).removeAllModifiers();
		
		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionBoost))
		{
			int i = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionBoost).getAmplifier();
			//if(!entity.isSneaking())
			{
				float percentIncrease = (i + 1) * 0.05f;
				
//				AttributeModifier speedModifier = new AttributeModifier(new UUID(213241, 3), "Potion Boost", percentIncrease, 0);
//				
//				event.entityLiving.getEntityAttribute(SharedMonsterAttributes.movementSpeed).applyModifier(speedModifier);
				
				if (event.entityLiving instanceof EntityPlayer)
				{
					EntityPlayer entityPlayer = (EntityPlayer) event.entityLiving;
					entityPlayer.stepHeight = 1.0f;
					entityPlayer.getEntityData().setBoolean("BM:HighStep", true);

					if ((entityPlayer.onGround || entityPlayer.capabilities.isFlying) && entityPlayer.moveForward > 0F)
						entityPlayer.moveFlying(0F, 1F, entityPlayer.capabilities.isFlying ? (percentIncrease / 2.0f) : percentIncrease);
				}
			}
		}

		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionProjProt))
		{
			int i = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionProjProt).getAmplifier();
			EntityLivingBase entity = event.entityLiving;
			int posX = (int) Math.round(entity.posX - 0.5f);
			int posY = (int) Math.round(entity.posY);
			int posZ = (int) Math.round(entity.posZ - 0.5f);
			int d0 = (int) ((i + 1) * 2.5);
			AxisAlignedBB axisalignedbb = AxisAlignedBB.getBoundingBox(posX - 0.5, posY - 0.5, posZ - 0.5, posX + 0.5, posY + 0.5, posZ + 0.5).expand(d0, d0, d0);
			List list = event.entityLiving.worldObj.getEntitiesWithinAABB(Entity.class, axisalignedbb);
			Iterator iterator = list.iterator();

			while (iterator.hasNext())
			{
				Entity projectile = (Entity) iterator.next();

				if (projectile == null)
				{
					continue;
				}

				if (!(projectile instanceof IProjectile) || (AlchemicalWizardry.isBotaniaLoaded && isManaBurst(projectile)))
				{
					continue;
				}

				Entity throwingEntity = null;

				if (projectile instanceof EntityArrow)
				{
					throwingEntity = ((EntityArrow) projectile).shootingEntity;
				} else if (projectile instanceof EnergyBlastProjectile)
				{
					throwingEntity = ((EnergyBlastProjectile) projectile).shootingEntity;
				} else if (projectile instanceof EntityThrowable)
				{
					throwingEntity = ((EntityThrowable) projectile).getThrower();
				}

				if (throwingEntity != null && throwingEntity.equals(entity))
				{
					continue;
				}

				double delX = projectile.posX - entity.posX;
				double delY = projectile.posY - entity.posY;
				double delZ = projectile.posZ - entity.posZ;

				double angle = (delX*projectile.motionX + delY*projectile.motionY + delZ*projectile.motionZ)/
						(Math.sqrt(delX * delX + delY * delY + delZ * delZ)*Math.sqrt(projectile.motionX*projectile.motionX + projectile.motionY* projectile.motionY + projectile.motionZ*projectile.motionZ));
				angle = Math.acos(angle);
				if (angle < 3*(Math.PI/4)) {
					//angle is < 135 degrees
					continue;
				}

				if (throwingEntity != null)
				{
					delX = -projectile.posX + throwingEntity.posX;
					delY = -projectile.posY + (throwingEntity.posY + throwingEntity.getEyeHeight());
					delZ = -projectile.posZ + throwingEntity.posZ;
				}

				double curVel = Math.sqrt(delX * delX + delY * delY + delZ * delZ);

				delX /= curVel;
				delY /= curVel;
				delZ /= curVel;
				double newVel = Math.sqrt(projectile.motionX * projectile.motionX + projectile.motionY * projectile.motionY + projectile.motionZ * projectile.motionZ);
				projectile.motionX = newVel * delX;
				projectile.motionY = newVel * delY;
				projectile.motionZ = newVel * delZ;
				//TODO make this not affect player's projectiles
			}
		}

		if (event.entityLiving.isPotionActive(AlchemicalWizardry.customPotionFlight))
		{
			if (event.entityLiving instanceof EntityPlayer)
			{
				EntityPlayer entityPlayer = (EntityPlayer) event.entityLiving;
				String ownerName = SpellHelper.getUsername(entityPlayer);
				playerFlightBuff.put(ownerName, true);
				entityPlayer.capabilities.allowFlying = true;
			}
		} else
		{
			if (event.entityLiving instanceof EntityPlayer)
			{
				EntityPlayer entityPlayer = (EntityPlayer) event.entityLiving;
				String ownerName = SpellHelper.getUsername(entityPlayer);

				if (!playerFlightBuff.containsKey(ownerName))
				{
					playerFlightBuff.put(ownerName, false);
				}

				if (playerFlightBuff.get(ownerName))
				{
					playerFlightBuff.put(ownerName, false);

					if (!entityPlayer.capabilities.isCreativeMode)
					{
						entityPlayer.capabilities.allowFlying = false;
						entityPlayer.capabilities.isFlying = false;
						entityPlayer.sendPlayerAbilities();
					}
				}
			}
		}

		if (entityLiving.isPotionActive(AlchemicalWizardry.customPotionFlameCloak))
		{
			entityLiving.worldObj.spawnParticle("flame", x + SpellHelper.gaussian(1), y - 1.3 + SpellHelper.gaussian(0.3), z + SpellHelper.gaussian(1), 0, 0.06d, 0);

			int i = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionFlameCloak).getAmplifier();
			double range = i * 0.5;

			List<Entity> entities = entityLiving.worldObj.isRemote ? null : SpellHelper.getEntitiesInRange(entityLiving.worldObj, x, y, z, range, range);
			EntityPlayer owner = ClaimGuard.playerOf(entityLiving);
			if (entities != null)
			{
				for (Entity entity : entities)
				{
					if (!entity.equals(entityLiving) && entity instanceof EntityLivingBase && !entity.isImmuneToFire() && !((EntityLivingBase) entity).isPotionActive(Potion.fireResistance) && (owner == null || ClaimGuard.canHarm(owner, entity)))
					{
						entity.setFire(3);
					}
				}
			}
		}

		if (entityLiving.isPotionActive(AlchemicalWizardry.customPotionIceCloak))
		{
			if (entityLiving.worldObj.getTotalWorldTime() % 2 == 0)
				entityLiving.worldObj.spawnParticle("reddust", x + SpellHelper.gaussian(1), y - 1.3 + SpellHelper.gaussian(0.3), z + SpellHelper.gaussian(1), 0x74, 0xbb, 0xfb);

			int r = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionIceCloak).getAmplifier();
			int horizRange = r + 1;
			int vertRange = 1;

			if (entityLiving instanceof EntityPlayer && !entityLiving.worldObj.isRemote)
			{
				for (int i = -horizRange; i <= horizRange; i++)
				{
					for (int k = -horizRange; k <= horizRange; k++)
					{
						for (int j = -vertRange - 1; j <= vertRange - 1; j++)
						{
							Block block = entityLiving.worldObj.getBlock(xPos + i, yPos + j, zPos + k);
							if ((block == Blocks.water || block == Blocks.flowing_water) && ClaimQuestions.LIQUIDS.mayTouch((EntityPlayer) entityLiving, entityLiving.worldObj, xPos + i, yPos + j, zPos + k))
							{
								SpellHelper.freezeWaterBlock(entityLiving.worldObj, xPos + i, yPos + j, zPos + k);
							}
						}
					}
				}
			}
		}

		if (entityLiving.isPotionActive(AlchemicalWizardry.customPotionHeavyHeart))
		{
			entityLiving.worldObj.spawnParticle("flame", x + SpellHelper.gaussian(1), y - 1.3 + SpellHelper.gaussian(0.3), z + SpellHelper.gaussian(1), 0, 0.06d, 0);

			int i = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionHeavyHeart).getAmplifier();
			double decrease = 0.025 * (i + 1);

			if (entityLiving.motionY > -0.9)
			{
				entityLiving.motionY -= decrease;
			}

			if(entityLiving instanceof EntityPlayer)
			{
				SpellHelper.setPlayerSpeedFromServer((EntityPlayer)entityLiving, entityLiving.motionX, entityLiving.motionY - decrease, entityLiving.motionZ);
			}
		}

		if (entityLiving.isPotionActive(AlchemicalWizardry.customPotionFireFuse))
		{
			entityLiving.worldObj.spawnParticle("flame", x + SpellHelper.gaussian(1), y - 1.3 + SpellHelper.gaussian(0.3), z + SpellHelper.gaussian(1), 0, 0.06d, 0);

			int r = event.entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionFireFuse).getAmplifier();
			int radius = r + 1;

			if (entityLiving.getActivePotionEffect(AlchemicalWizardry.customPotionFireFuse).getDuration() == 1 && !entityLiving.worldObj.isRemote)
			{
				HarmlessEffects.explosion(entityLiving.worldObj, ClaimGuard.owner(entityLiving.worldObj, entityLiving.getEntityData().getString("BM:FireFuseOwner")), null, x, y, z, radius);
			}
		}
	}

//    @SubscribeEvent(priority = EventPriority.LOWEST)
//    public void onTelepose(TeleposeEvent event) {
//
//		AlchemicalWizardry.logger.info(event.initialBlock + ":" + event.initialMetadata);
//		AlchemicalWizardry.logger.info(event.finalBlock + ":" + event.finalMetadata);
//
//        for (int i = 0; i < BloodMagicConfiguration.teleposerBlacklist.length; i++) {
//            String[] blockData = BloodMagicConfiguration.teleposerBlacklist[i].split(":");
//
//            // If the block follows full syntax: modid:blockname:meta
//            if (blockData.length == 3) {
//
//                Block block = GameRegistry.findBlock(blockData[0], blockData[1]);
//                int meta;
//
//                // Check if it's an int, if so, parse it. If not, set meta to 0 to avoid crashing.
//                if (isInteger(blockData[2]))
//                    meta = Integer.parseInt(blockData[2]);
//                else if (blockData[2].equals("*"))
//                    meta = OreDictionary.WILDCARD_VALUE;
//                else
//                    meta = 0;
//
//				AlchemicalWizardry.logger.info(block + ":" + meta);
//
//                if (block != null) {
//					if ((block == event.initialBlock || block == event.finalBlock) && (meta == event.initialMetadata || meta == event.finalMetadata || meta == OreDictionary.WILDCARD_VALUE)) {
//						event.setCanceled(true);
//						return;
//					}
//				}
//
//            // If the block uses shorthand syntax: modid:blockname
//            } else if (blockData.length == 2) {
//
//                Block block = GameRegistry.findBlock(blockData[0], blockData[1]);
//                int meta = 0;
//
//                if (block != null) {
//					if ((block == event.initialBlock && (meta == event.initialMetadata || meta == OreDictionary.WILDCARD_VALUE)) || (block == event.finalBlock && (meta == event.finalMetadata || meta == OreDictionary.WILDCARD_VALUE))) {
//						event.setCanceled(true);
//						return;
//					}
//				}
//            }
//        }
//    }

	@SubscribeEvent
	public void onTelepose(TeleposeEvent event) {
		BlockStack initialBlock = new BlockStack(event.initialBlock, event.initialMetadata);
		BlockStack finalBlock = new BlockStack(event.finalBlock, event.finalMetadata);

		if (teleposerBlacklist.contains(initialBlock) || teleposerBlacklist.contains(finalBlock))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public void onEntityDeath(LivingDeathEvent event)
	{
		EntityLivingBase entityLiving = event.entityLiving;

		if (entityLiving instanceof IDemon && event.source.getEntity() instanceof EntityPlayer)
		{
			EntityPlayer player = (EntityPlayer) event.source.getEntity();

			player.addStat(ModAchievements.demonSpawn, 1);
		}
        if (entityLiving instanceof IHoardDemon && event.source.getEntity() instanceof EntityPlayer)
        {
            EntityPlayer player = (EntityPlayer) event.source.getEntity();

            player.addStat(ModAchievements.demons, 1);
        }
	}

	@SubscribeEvent
	public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
		if (event.modID.equals("AWWayofTime")) {
			BloodMagicConfiguration.syncConfig();
			AlchemicalWizardry.logger.info("Refreshing configuration file.");
		}
	}

	@Optional.Method(modid = "Botania")
	private boolean isManaBurst(Entity entity)
	{
		if(entity instanceof IManaBurst) {
            ItemStack lens = ((IManaBurst)entity).getSourceLens();
            return !(lens.getItemDamage()!=8 && lens.getItemDamage()!=11);
        }
        else
            return false;
	}
}
