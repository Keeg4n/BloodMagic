package WayofTime.alchemicalWizardry.common.omega;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.items.armour.OmegaArmour;

/**
 * The flight of Omega Armour that was made with stability glyphs: free while the full set is worn and has a charge. The flight itself is the
 * potion effect of the mod, given for a short time and renewed.
 */
public final class OmegaFlight
{
	private static final String STATE = "BM:OmegaFlight";
	private static final byte OFF = 0;
	private static final byte ON = 1;
	/** Somebody else has switched the flight off. The armour tries again after a while. */
	private static final byte REFUSED = 2;
	/** World time of the last start and of the last refusal. */
	private static final String STARTED = "BM:OmegaFlightStart";
	private static final String REFUSED_AT = "BM:OmegaFlightRefused";
	/** World and game mode of the last tick with the flight: a change of them switches it off too, and that is no refusal. */
	private static final String PLACE = "BM:OmegaFlightPlace";
	
	private OmegaFlight()
	{
	}
	
	/** Every tick of the player, server side only. */
	public static void update(EntityPlayer player)
	{
		byte state = player.getEntityData().getByte(STATE);
		boolean worn = isWorn(player);
		if(state == REFUSED && worn && mayRetry(player))
		{
			state = OFF;
		}
		
		if(!worn || state != REFUSED && OmegaArmour.isAsleep(player.inventory.armorInventory[2]))
		{
			end(player, state, OFF);
		}else if(state != REFUSED && (state == OFF || needsRenewal(player)))
		{
			if(state == OFF)
			{
				player.getEntityData().setLong(STARTED, player.worldObj.getTotalWorldTime());
			}
			player.getEntityData().setByte(STATE, ON);
			player.getEntityData().setInteger(PLACE, placeOf(player));
			player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionFlight.id, 30, 0, true));
		}
	}
	
	private static boolean needsRenewal(EntityPlayer player)
	{
		//An effect without the flight means that somebody has just switched it off, PotionFlight deals with it
		return !player.isPotionActive(AlchemicalWizardry.customPotionFlight) || player.capabilities.allowFlying && player.ticksExisted % 20 == 0;
	}
	
	/** Every tick of the player: flies forward as fast as awakened ichorcloth. Only the client of the player knows which keys are pressed. */
	public static void speedUp(EntityPlayer player)
	{
		if(player.capabilities.isFlying && player.moveForward > 0 && isWorn(player) && !OmegaArmour.isAsleep(player.inventory.armorInventory[2]))
		{
			player.moveFlying(0, 1, AlchemicalWizardry.omegaFlightBoost);
		}
	}
	
	/** The flight was switched off by somebody else: by a plugin, or by the game itself together with a new world or game mode. */
	public static void refuse(EntityPlayer player)
	{
		NBTTagCompound data = player.getEntityData();
		if(data.getByte(STATE) != ON)
		{
			return;
		}
		if(data.getInteger(PLACE) != placeOf(player))
		{
			end(player, ON, OFF);
			return;
		}
		long now = player.worldObj.getTotalWorldTime();
		end(player, ON, REFUSED);
		data.setLong(REFUSED_AT, now);
		//A plugin that refuses every try is told about only once
		if(now - data.getLong(STARTED) > 40)
		{
			player.addChatMessage(new ChatComponentTranslation("message.omegaarmour.flightoff", AlchemicalWizardry.omegaFlightRetry));
		}
	}
	
	private static boolean mayRetry(EntityPlayer player)
	{
		long passed = player.worldObj.getTotalWorldTime() - player.getEntityData().getLong(REFUSED_AT);
		return AlchemicalWizardry.omegaFlightRetry > 0 && (passed < 0 || passed >= 20 * AlchemicalWizardry.omegaFlightRetry);
	}
	
	private static int placeOf(EntityPlayer player)
	{
		int mode = player instanceof EntityPlayerMP ? ((EntityPlayerMP)player).theItemInWorldManager.getGameType().getID() : 0;
		return player.dimension * 8 + mode;
	}
	
	private static void end(EntityPlayer player, byte state, byte next)
	{
		if(state == ON)
		{
			//The last flight effect still runs for a moment, then the player comes down softly
			player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionFeatherFall.id, 230, 0, true));
		}
		if(state != next)
		{
			player.getEntityData().setByte(STATE, next);
		}
	}
	
	private static boolean isWorn(EntityPlayer player)
	{
		OmegaParadigm paradigm = OmegaRegistry.getOmegaParadigmOfWeilder(player);
		ItemStack chest = player.inventory.armorInventory[2];
		return paradigm != null && OmegaArmour.hasFlight(chest) && paradigm.isPlayerWearingFullSet(player) && SoulNetworkHandler.mayUse(chest, player);
	}
}
