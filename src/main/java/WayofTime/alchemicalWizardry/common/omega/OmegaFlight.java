package WayofTime.alchemicalWizardry.common.omega;

import net.minecraft.entity.player.EntityPlayer;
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
	/** Somebody else has switched the flight off. It stays off until the armour is put on again. */
	private static final byte REFUSED = 2;
	
	private OmegaFlight()
	{
	}
	
	/** Every tick of the player, server side only. */
	public static void update(EntityPlayer player)
	{
		byte state = player.getEntityData().getByte(STATE);
		boolean worn = isWorn(player);
		
		if(!worn || state != REFUSED && OmegaArmour.isAsleep(player.inventory.armorInventory[2]))
		{
			end(player, state, OFF);
		}else if(state != REFUSED && (state == OFF || player.ticksExisted % 20 == 0 || !player.isPotionActive(AlchemicalWizardry.customPotionFlight)))
		{
			player.getEntityData().setByte(STATE, ON);
			player.addPotionEffect(new PotionEffect(AlchemicalWizardry.customPotionFlight.id, 30, 0, true));
		}
	}
	
	/** Every tick of the player: flies forward as fast as awakened ichorcloth. Only the client of the player knows which keys are pressed. */
	public static void speedUp(EntityPlayer player)
	{
		if(player.capabilities.isFlying && player.moveForward > 0 && isWorn(player) && !OmegaArmour.isAsleep(player.inventory.armorInventory[2]))
		{
			player.moveFlying(0, 1, AlchemicalWizardry.omegaFlightBoost);
		}
	}
	
	/** The server or a plugin has switched the flight off. */
	public static void refuse(EntityPlayer player)
	{
		if(player.getEntityData().getByte(STATE) == ON)
		{
			end(player, ON, REFUSED);
			player.addChatMessage(new ChatComponentTranslation("message.omegaarmour.flightoff"));
		}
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
