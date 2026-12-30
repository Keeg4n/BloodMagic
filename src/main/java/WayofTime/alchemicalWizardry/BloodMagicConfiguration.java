package WayofTime.alchemicalWizardry;

import java.util.Arrays;
import java.io.File;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import WayofTime.alchemicalWizardry.api.BlockStack;
import WayofTime.alchemicalWizardry.common.AlchemicalWizardryEventHooks;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.common.config.Configuration;
import WayofTime.alchemicalWizardry.api.rituals.Rituals;
import WayofTime.alchemicalWizardry.api.spell.SpellSettings;
import WayofTime.alchemicalWizardry.client.renderer.ColourThreshold;
import WayofTime.alchemicalWizardry.client.renderer.RenderHelper;
import WayofTime.alchemicalWizardry.common.block.ImperfectRitualStone;
import WayofTime.alchemicalWizardry.common.demonVillage.DemonVillagePath;
import WayofTime.alchemicalWizardry.common.demonVillage.tileEntity.TEDemonPortal;
import WayofTime.alchemicalWizardry.common.items.armour.BoundArmour;
import WayofTime.alchemicalWizardry.common.rituals.RitualEffectAnimalGrowth;
import WayofTime.alchemicalWizardry.common.rituals.RitualEffectEllipsoid;
import WayofTime.alchemicalWizardry.common.rituals.RitualEffectFlight;
import WayofTime.alchemicalWizardry.common.rituals.RitualEffectItemRouting;
import WayofTime.alchemicalWizardry.common.summoning.meteor.MeteorParadigm;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Created with IntelliJ IDEA.
 * User: Pokefenn
 * Date: 17/01/14
 * Time: 19:50
 */
public class BloodMagicConfiguration
{
	private static final String DEFAULT_COLOR_LIST = "100,f; 80,7; 60,e; 40,6; 25,c; 10,4";
	public static final List<ColourThreshold> colorList = new ArrayList<ColourThreshold>();

	public static Configuration config;

    public static String[] teleposerBlacklist;
    public static String[] blacklist = {};

	public static void init(File configFile)
	{
		for (String s : DEFAULT_COLOR_LIST.split(";"))
		{
			String[] ct = s.split(",");
			colorList.add(new ColourThreshold(Integer.valueOf(ct[0].trim()), ct[1].trim()));
		}

		config = new Configuration(configFile);

		try
		{
			config.load();
			syncConfig();

		} catch (Exception e)
		{
			AlchemicalWizardry.logger.error("There has been a problem loading the configuration, go ask on the forums :p");

		} finally
		{
			config.save();
		}
	}

	public static void syncConfig()
	{
		AlchemicalWizardry.standardBindingAgentDungeonChance = config.get("Dungeon Loot Chances", "standardBindingAgent", 30).getInt();
		AlchemicalWizardry.mundanePowerCatalystDungeonChance = config.get("Dungeon Loot Chances", "mundanePowerCatalyst", 20).getInt();
		AlchemicalWizardry.averagePowerCatalystDungeonChance = config.get("Dungeon Loot Chances", "averagePowerCatalyst", 10).getInt();
		AlchemicalWizardry.greaterPowerCatalystDungeonChance = config.get("Dungeon Loot Chances", "greaterPowerCatalyst", 5).getInt();
		AlchemicalWizardry.mundaneLengtheningCatalystDungeonChance = config.get("Dungeon Loot Chances", "mundaneLengtheningCatalyst", 20).getInt();
		AlchemicalWizardry.averageLengtheningCatalystDungeonChance = config.get("Dungeon Loot Chances", "averageLengtheningCatalyst", 10).getInt();
		AlchemicalWizardry.greaterLengtheningCatalystDungeonChance = config.get("Dungeon Loot Chances", "greaterLengtheningCatalyst", 5).getInt();
		AlchemicalWizardry.customPotionDrowningID = config.get("Potion ID", "Drowning", 100).getInt();
		AlchemicalWizardry.customPotionBoostID = config.get("Potion ID", "Boost", 101).getInt();
		AlchemicalWizardry.customPotionProjProtID = config.get("Potion ID", "ProjProt", 102).getInt();
		AlchemicalWizardry.customPotionInhibitID = config.get("Potion ID", "Inhibit", 103).getInt();
		AlchemicalWizardry.customPotionFlightID = config.get("Potion ID", "Flight", 104).getInt();
		AlchemicalWizardry.customPotionReciprocationID = config.get("Potion ID", "Reciprocation", 105).getInt();
		AlchemicalWizardry.customPotionFlameCloakID = config.get("Potion ID", "FlameCloak", 106).getInt();
		AlchemicalWizardry.customPotionIceCloakID = config.get("Potion ID", "IceCloak", 107).getInt();
		AlchemicalWizardry.customPotionHeavyHeartID = config.get("Potion ID", "HeavyHeart", 108).getInt();
		AlchemicalWizardry.customPotionFireFuseID = config.get("Potion ID", "FireFuse", 109).getInt();
		AlchemicalWizardry.customPotionPlanarBindingID = config.get("Potion ID", "PlanarBinding", 110).getInt();
		AlchemicalWizardry.customPotionSoulFrayID = config.get("Potion ID", "SoulFray", 111).getInt();
		AlchemicalWizardry.customPotionSoulHardenID = config.get("Potion ID", "SoulHarden", 112).getInt();
		AlchemicalWizardry.customPotionDeafID = config.get("Potion ID", "Deaf", 113).getInt();
		AlchemicalWizardry.customPotionFeatherFallID = config.get("Potion ID", "FeatherFall", 114).getInt();
		AlchemicalWizardry.customPotionDemonCloakID = config.get("Potion ID", "DemonCloak", 115).getInt();
		AlchemicalWizardry.customPotionAmphibianID = config.get("Potion ID", "Amphibian", 116).getInt();

		MeteorParadigm.maxChance = config.get("meteor", "maxChance", 1000).getInt();
		AlchemicalWizardry.doMeteorsDestroyBlocks = config.get("meteor", "doMeteorsDestroyBlocks", true).getBoolean(true);
		AlchemicalWizardry.diamondMeteorArray = config.get("meteor", "diamondMeteor", new String[]{"oreDiamond", "100", "oreEmerald", "75", "oreCinnabar", "200", "oreAmber", "200"}).getStringList();
		AlchemicalWizardry.diamondMeteorRadius = config.get("meteor", "diamondMeteorRadius", 5).getInt();
		AlchemicalWizardry.stoneMeteorArray = config.get("meteor", "stoneBlockMeteor", new String[]{"oreCoal", "150", "oreApatite", "50", "oreIron", "50"}).getStringList();
		AlchemicalWizardry.stoneMeteorRadius = config.get("meteor", "stoneMeteorRadius", 16).getInt();
		AlchemicalWizardry.ironBlockMeteorArray = config.get("meteor", "ironBlockMeteor", new String[]{"oreIron", "400", "oreGold", "30", "oreCopper", "200", "oreTin", "140", "oreSilver", "70", "oreLead", "80", "oreLapis", "60", "oreRedstone", "100"}).getStringList();
		AlchemicalWizardry.ironBlockMeteorRadius = config.get("meteor", "ironBlockMeteorRadius", 7).getInt();
		AlchemicalWizardry.netherStarMeteorArray = config.get("meteor", "netherStarMeteor", new String[]{"oreDiamond", "150", "oreEmerald", "100", "oreQuartz", "250", "oreSunstone", "5", "oreMoonstone", "50", "oreIridium", "5", "oreCertusQuartz", "150"}).getStringList();
		AlchemicalWizardry.netherStarMeteorRadius = config.get("meteor", "netherStarMeteorRadius", 3).getInt();

		AlchemicalWizardry.additionalMeteors = config.get("meteor", "additionalMeteors", new String[]{
				"divinerpg:arlemiteBlock | 5 | 500000 | divinerpg:arlemiteOre | divinerpg:realmiteOre, 150, divinerpg:rupeeOre, 60, divinerpg:arlemiteOre, 50",
				"divinerpg:netheriteBlock | 5 | 500000 | divinerpg:netheriteOre | divinerpg:bloodgemOre, 80, divinerpg:netheriteOre, 60, oreQuartz, 200",
				"divinerpg:mortumBlock | 5 | 4000000 | divinerpg:mortumOre | divinerpg:edenOre, 40, divinerpg:wildwoodOre, 35, divinerpg:apalachiaOre, 30, divinerpg:skythernOre, 25, divinerpg:mortumOre, 20",
				"Thaumcraft:blockCosmeticSolid:4 | 5 | 500000 | Thaumcraft:blockCustomOre:6 | Thaumcraft:blockCustomOre:0, 80, Thaumcraft:blockCustomOre:7, 80, Thaumcraft:blockCustomOre:1, 30, Thaumcraft:blockCustomOre:2, 30, Thaumcraft:blockCustomOre:3, 30, Thaumcraft:blockCustomOre:4, 30, Thaumcraft:blockCustomOre:5, 30, Thaumcraft:blockCustomOre:6, 30"},
				"Meteors with blocks of other mods: item for the ritual | radius | LP for the fall | block in the middle | block, chance, block, chance... Names are from the ore dictionary, mod:block or mod:block:metadata. The chances are out of maxChance.").getStringList();

		AlchemicalWizardry.allowedCrushedOresArray = config.get("oreCrushing", "allowedOres", new String[]{"iron", "gold", "copper", "tin", "lead", "silver", "osmium"}).getStringList();

		AlchemicalWizardry.wimpySettings = config.get("WimpySettings", "IDontLikeFun", false).getBoolean(false);
		AlchemicalWizardry.respawnWithDebuff = config.get("WimpySettings", "RespawnWithDebuff", true).getBoolean();
		AlchemicalWizardry.causeHungerWithRegen = config.get("WimpySettings", "causeHungerWithRegen", true).getBoolean();
		AlchemicalWizardry.causeHungerChatMessage = config.get("WimpySettings", "causeHungerChatMessage", true).getBoolean();
//		AlchemicalWizardry.lockdownAltar = config.get("WimpySettings", "LockdownAltarWithRegen", true).getBoolean();
		AlchemicalWizardry.lockdownAltar = false;
		AlchemicalWizardry.disableBoundToolsRightClick = config.get("WimpySettings", "disableBoundToolsRightClick", false).getBoolean(false);
		AlchemicalWizardry.allowForeignItems = config.get("WimpySettings", "allowForeignItems", false, "Let players use sigils, bound tools and spell crystals bound to somebody else. The LP come from the network of the owner. Set the same value on the clients.").getBoolean(false);

		AlchemicalWizardry.sacrificeLPPerHealth = Math.max(0, config.get("Sacrifice", "lpPerHealth", 10, "Dagger of Sacrifice: LP for every point of health that a hostile mob has above 20, on top of the usual 500.").getInt(10));
		AlchemicalWizardry.sacrificeLPLimit = Math.max(500, config.get("Sacrifice", "lpLimit", 2000, "Dagger of Sacrifice: the most LP for one hostile mob, before the runes of the altar. A villager gives 2000.").getInt(2000));
		AlchemicalWizardry.sacrificeHealthLimit = Math.max(20, config.get("Sacrifice", "healthLimit", 400, "Dagger of Sacrifice: creatures with more health are not sacrificed, those are bosses that their mod has not marked as bosses.").getInt(400));
		AlchemicalWizardry.machinesMaySacrifice = config.get("Sacrifice", "machines", true, "Let the Dagger of Sacrifice work in the Dynamism Tablet, with golems and other machines.").getBoolean(true);

		AlchemicalWizardry.boundArmourNeedsFullSet = config.get("Armour", "boundArmourNeedsFullSet", true, "Bound and Omega Armour protect only when all four pieces are worn. If false, every piece takes its quarter of the damage.").getBoolean(true);
		AlchemicalWizardry.armourStrengthWithoutLP = (float) Math.max(0, Math.min(1, config.get("Armour", "armourStrengthWithoutLP", 0.5, "Part of the protection of Bound and Omega Armour that is left while the network can not pay for their damage. 1 - full protection, 0 - none.").getDouble(0.5)));
		AlchemicalWizardry.omegaDamageAbsorption = (float) Math.max(0, Math.min(1, config.get("Armour", "omegaDamageAbsorption", 1.0, "Part of every hit that charged Omega Armour takes instead of the wearer. 1 - everything. What is left goes through the armour as with Bound Armour.").getDouble(1.0)));
		AlchemicalWizardry.omegaCharge = Math.max(4, config.get("Armour", "omegaCharge", 1000, "Damage that the full set of Omega Armour takes before it is empty. A better ritual structure gives more.").getInt(1000));
		AlchemicalWizardry.omegaChargePerSecond = (float) Math.max(0, config.get("Armour", "omegaChargePerSecond", 10.0, "How much of the charge the full set gets back from the network of the owner every second, when there was no hit for omegaRegenPause ticks.").getDouble(10.0));
		AlchemicalWizardry.omegaLPPerDamage = Math.max(1, config.get("Armour", "omegaLPPerDamage", 75, "LP for one point of the charge, that is for one point of damage (half a heart) that Omega Armour has taken.").getInt(75));
		AlchemicalWizardry.omegaRegenPause = Math.max(0, config.get("Armour", "omegaRegenPause", 400, "Ticks without a hit before the charge and the additional health of Omega Armour start to grow back.").getInt(400));
		AlchemicalWizardry.omegaKeyCooldown = Math.max(20, config.get("Armour", "omegaKeyCooldown", 100, "Ticks between two uses of the Omega Armour key.").getInt(100));
		AlchemicalWizardry.omegaKeyCharge = Math.max(0, config.get("Armour", "omegaKeyCharge", 20, "How much of the charge one use of the Omega Armour key takes.").getInt(20));
		AlchemicalWizardry.omegaFlightGlyphs = Math.max(0, config.get("Armour", "omegaFlightStabilityGlyphs", 128, "Stability glyphs in the walls around the ritual Symmetry of the Omega that make the armour fly.").getInt(128));
		AlchemicalWizardry.omegaFlightRetry = Math.max(0, config.get("Armour", "omegaFlightRetry", 10, "Seconds after which Omega Armour tries to fly again when the server or a plugin has switched its flight off. 0 - only after the armour is put on again.").getInt(10));
		AlchemicalWizardry.omegaFlightBoost = (float) Math.max(0, config.get("Armour", "omegaFlightBoost", 0.075, "Additional speed of the Omega Armour in flight, read by the client. The game itself has 0.05, awakened ichorcloth adds 0.075.").getDouble(0.075));
		AlchemicalWizardry.boundToolCost = Math.max(0, config.get("Bound Tools", "lpPerBlock", 8, "LP for every block taken by the right click of the bound pickaxe, axe and shovel.").getInt(8));

		AlchemicalWizardry.bloodPackHealth = (float) Math.max(0.1, Math.min(1, config.get("Blood Pack in Armour", "health", 0.7, "Blood Letter's Pack inside worn Bound Armour: it takes health only above this part of the full health. 1 - never.").getDouble(0.7)));
		AlchemicalWizardry.bloodPackPause = Math.max(0, config.get("Blood Pack in Armour", "pause", 200, "Ticks without a hit before the pack in the armour takes health again.").getInt(200));
		AlchemicalWizardry.bloodPackRefund = (float) Math.max(0, Math.min(0.9, config.get("Blood Pack in Armour", "refund", 0.4, "Part of the LP price of a block that comes back: stone for the bound pickaxe, wood for the axe, earth, sand, clay and snow for the shovel.").getDouble(0.4)));
		AlchemicalWizardry.bloodPackSwordLP = Math.max(0, config.get("Blood Pack in Armour", "swordLPPerDamage", 10, "LP for one point of damage of the bound sword to a hostile mob.").getInt(10));
		AlchemicalWizardry.bloodPackSwordLimit = Math.max(0, config.get("Blood Pack in Armour", "swordLPPerMinute", 2000, "The most LP that the bound sword brings in a minute.").getInt(2000));

		AlchemicalWizardry.ritualDisabledWater = config.get("Ritual Blacklist", "Ritual of the Full Spring", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledLava = config.get("Ritual Blacklist", "Serenade of the Nether", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledGreenGrove = config.get("Ritual Blacklist", "Ritual of the Green Grove", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledInterdiction = config.get("Ritual Blacklist", "Interdiction Ritual", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledContainment = config.get("Ritual Blacklist", "Ritual of Containment", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledBinding = config.get("Ritual Blacklist", "Ritual of Binding", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledUnbinding = config.get("Ritual Blacklist", "Ritual of Unbinding", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledHighJump = config.get("Ritual Blacklist", "Ritual of the High Jump", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledMagnetism = config.get("Ritual Blacklist", "Ritual of Magnetism", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledCrusher = config.get("Ritual Blacklist", "Ritual of the Crusher", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledSpeed = config.get("Ritual Blacklist", "Ritual of Speed", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledAnimalGrowth = config.get("Ritual Blacklist", "Ritual of the Shepherd", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledSuffering = config.get("Ritual Blacklist", "Well of Suffering", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledRegen = config.get("Ritual Blacklist", "Ritual of Regeneration", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledFeatheredKnife = config.get("Ritual Blacklist", "Ritual of the Feathered Knife", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledFeatheredEarth = config.get("Ritual Blacklist", "Ritual of the Feathered Earth", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledGaia = config.get("Ritual Blacklist", "Ritual of Gaia's Transformation", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledCondor = config.get("Ritual Blacklist", "Reverence of the Condor", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledFallingTower = config.get("Ritual Blacklist", "Mark of the Falling Tower", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledBalladOfAlchemy = config.get("Ritual Blacklist", "Ballad of Alchemy", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledExpulsion = config.get("Ritual Blacklist", "Aura of Expulsion", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledSuppression = config.get("Ritual Blacklist", "Dome of Supression", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledZephyr = config.get("Ritual Blacklist", "Call of the Zephyr", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledHarvest = config.get("Ritual Blacklist", "Reap of the Harvest Moon", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledConduit = config.get("Ritual Blacklist", "Cry of the Eternal Soul", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledEllipsoid = config.get("Ritual Blacklist", "Focus of the Ellipsoid", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledEvaporation = config.get("Ritual Blacklist", "Song of Evaporation", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledSpawnWard = config.get("Ritual Blacklist", "Ward of Sacrosanctity", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledVeilOfEvil = config.get("Ritual Blacklist", "Veil of Evil", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledFullStomach = config.get("Ritual Blacklist", "Requiem of the Satiated Stomach", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledConvocation = config.get("Ritual Blacklist", "Convocation of the Damned", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledSymmetry = config.get("Ritual Blacklist", "Symmetry of the Omega", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledStalling = config.get("Ritual Blacklist", "Duet of the Fused Souls", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledCrafting = config.get("Ritual Blacklist", "Rhythm of the Beating Anvil", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledPhantomHands = config.get("Ritual Blacklist", "Orchestra of the Phantom Hands", false).getBoolean(false);
		AlchemicalWizardry.ritualDisabledSphereIsland = config.get("Ritual Blacklist", "Birth of the Bastion", false).getBoolean(false);

		AlchemicalWizardry.ritualWeakDisabledNight = config.get("Ritual Blacklist.Weak", "Night", false).getBoolean(false);
		AlchemicalWizardry.ritualWeakDisabledResistance = config.get("Ritual Blacklist.Weak", "Resistance", false).getBoolean(false);
		AlchemicalWizardry.ritualWeakDisabledThunderstorm = config.get("Ritual Blacklist.Weak", "Thunderstorm", false).getBoolean(false);
		AlchemicalWizardry.ritualWeakDisabledZombie = config.get("Ritual Blacklist.Weak", "Zombie", false).getBoolean(false);
		ImperfectRitualStone.cooldownSeconds = config.get("Ritual Blacklist.Weak", "Cooldown Seconds", 10, "Pause between two weak rituals of one player.").getInt();

		AlchemicalWizardry.potionDisableRegen = config.get("Alchemy Potion Blacklist", "Regeneration", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableNightVision = config.get("Alchemy Potion Blacklist", "Night Vision", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableFireResistance = config.get("Alchemy Potion Blacklist", "Fire Resistance", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableWaterBreathing = config.get("Alchemy Potion Blacklist", "Water Breathing", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableMoveSpeed = config.get("Alchemy Potion Blacklist", "Move Speed", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableInstantHealth = config.get("Alchemy Potion Blacklist", "Instant Health", false).getBoolean(false);
	    AlchemicalWizardry.potionDisablePoison = config.get("Alchemy Potion Blacklist", "Poison", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableBlindness = config.get("Alchemy Potion Blacklist", "Blindness", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableWeakness = config.get("Alchemy Potion Blacklist", "Weakness", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableStrength = config.get("Alchemy Potion Blacklist", "Strength", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableJumpBoost = config.get("Alchemy Potion Blacklist", "Jump Boost", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableSlowness = config.get("Alchemy Potion Blacklist", "Slowness", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableMining = config.get("Alchemy Potion Blacklist", "Mining Speed", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableDrowning = config.get("Alchemy Potion Blacklist", "Drowning", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableInvisibility = config.get("Alchemy Potion Blacklist", "Invisibility", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableResistance = config.get("Alchemy Potion Blacklist", "Resistance", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableSaturation = config.get("Alchemy Potion Blacklist", "Saturation", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableHealthBoost = config.get("Alchemy Potion Blacklist", "Health Boost", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableAbsorption = config.get("Alchemy Potion Blacklist", "Absorption", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableBoost = config.get("Alchemy Potion Blacklist", "Boost", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableFlight = config.get("Alchemy Potion Blacklist", "Flight", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableReciprocation = config.get("Alchemy Potion Blacklist", "Reciprocation", false).getBoolean(false);
	    AlchemicalWizardry.potionDisablePlanarBinding = config.get("Alchemy Potion Blacklist", "Planar Binding", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableSoulFray = config.get("Alchemy Potion Blacklist", "Soul Fray", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableSoulHarden = config.get("Alchemy Potion Blacklist", "Soul Harden", false).getBoolean(false);
	    AlchemicalWizardry.potionDisableDeafness = config.get("Alchemy Potion Blacklist", "Deafness", false).getBoolean(false);

        teleposerBlacklist = config.get("Teleposer Blacklist", "Blacklist", blacklist, "Stops specified blocks from being teleposed. Put entries on new lines. Valid syntax is: \nmodid:blockname:meta").getStringList();
		buildTeleposerBlacklist();

		String tempDemonConfigs = "Demon Configs";
		TEDemonPortal.buildingGridDelay = config.get(tempDemonConfigs, "Building Grid Delay", 25).getInt();
		TEDemonPortal.roadGridDelay = config.get(tempDemonConfigs, "Road Grid Delay", 10).getInt();
		TEDemonPortal.demonHoardDelay = config.get(tempDemonConfigs, "Demon Hoard Delay", 40).getInt();
		TEDemonPortal.demonRoadChance = (float)(config.get(tempDemonConfigs, "Demon Road Chance", 0.3f).getDouble());
		TEDemonPortal.demonHouseChance = (float)(config.get(tempDemonConfigs, "Demon House Chance", 0.6f).getDouble());
		TEDemonPortal.demonPortalChance = (float)(config.get(tempDemonConfigs, "Demon Portal Chance", 0.5f).getDouble());
		TEDemonPortal.demonHoardChance = (float)(config.get(tempDemonConfigs, "Demon Hoard Chance", 0.8f).getDouble());
		TEDemonPortal.portalTickRate = (float)(config.get(tempDemonConfigs, "Portal Tick Rate", 0.1f).getDouble());
		
		DemonVillagePath.canGoDown = config.get(tempDemonConfigs, "canRoadGoDown", true).getBoolean();
		DemonVillagePath.tunnelIfObstructed = config.get(tempDemonConfigs, "tunnelIfObstructed", false).getBoolean();
		DemonVillagePath.createBridgeInAirIfObstructed = config.get(tempDemonConfigs, "createBridgeInAirIfObstructed", false).getBoolean();

		TEDemonPortal.limit = config.get(tempDemonConfigs, "Village Radius In Cells", 10, "How far a demon village grows from its portal to every side, in cells of 5 blocks: 10 = 52 blocks, 100 = 502 blocks.\nReplaces demonGridSpaceLimit, the old value is not read any more.").getInt();
		TEDemonPortal.demonLimit = config.get(tempDemonConfigs, "Living Demon Limit", 25, "How many living demons one portal may have, killed demons are replaced.\nReplaces demonHoardLimit, the old value is not read any more.").getInt();
		TEDemonPortal.growthHours = config.get(tempDemonConfigs, "Village Growth Hours", 24, "The village stops building after this many hours with the portal's chunk loaded, 0 = no time limit.").getInt();
		TEDemonPortal.minPortalDistance = config.get(tempDemonConfigs, "Min Distance Between Portals", 256, "In blocks within one world, a portal closer to another one does not open. 0 = no limit.").getInt();
		TEDemonPortal.blocksPerTick = Math.max(1, config.get(tempDemonConfigs, "Village Blocks Per Tick", 400, "A building is built over several ticks, this many blocks in each.").getInt());
		
		AlchemicalWizardry.isDemonRitualCreativeOnly = config.get(tempDemonConfigs, "IsDemonRitualCreativeOnly", false).getBoolean();
		
		BoundArmour.tryComplexRendering = config.get("WimpySettings", "UseFancyBoundArmour", true).getBoolean(true);
		
//		ItemIncense.itemDuration = config.get("TestIncenseSettings", "ItemDuration", 100).getInt();
//		ItemIncense.minValue = config.get("TestIncenseSettings", "MinValue", 0).getInt();
//		ItemIncense.maxValue = config.get("TestIncenseSettings", "MaxValue", 100).getInt();
//		PlayerSacrificeHandler.scalingOfSacrifice = (float) config.get("TestIncenseSettings", "ScalingFactor", 0.0025f).getDouble();
//		PlayerSacrificeHandler.soulFrayDuration = config.get("TestIncenseSettings", "SoulFrayDuration", 400).getInt();

		String complexSpells = "ComplexSpells";
		config.addCustomCategoryComment(complexSpells, "Limits of the Complex Spell Crystal");
		SpellSettings.setDisabledEffects(config.get(complexSpells, "switchedOffEffects", new String[]{"melee.earth.default", "melee.earth.defensive"},
				"Effects that do nothing and cost nothing: paradigm.element.modifier, where paradigm is projectile, self, melee or tool, element is fire, ice, wind or earth, modifier is default, offensive, defensive or environmental").getStringList());
		SpellSettings.cooldownTicks = config.get(complexSpells, "cooldown", 20, "Ticks between two casts of one player, strong effects have a longer pause of their own").getInt();
		SpellSettings.maxBlocksPerCast = config.get(complexSpells, "blocksPerCast", 729, "Blocks that one cast, one projectile or one block dug by the spell tool may change, 0 - no limit").getInt();
		SpellSettings.maxUpgrades = config.get(complexSpells, "maxUpgradeLevel", 3, "Upgrades that count in one effect, each kind on its own. The spells are balanced for 3, 0 - no limit").getInt();
		SpellSettings.maxEffects = config.get(complexSpells, "maxEffects", 0, "Effects in one spell (their damage adds up), 0 - no limit").getInt();
		SpellSettings.maxProjectileDistance = config.get(complexSpells, "projectileRange", 8, "Blocks a spell projectile flies from the place where it was fired, 0 - no limit").getInt();
		SpellSettings.setBlockLists(
				config.get(complexSpells, "naturalBlocks", new String[]{"minecraft:stone", "minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:dirt", "minecraft:grass", "minecraft:mycelium", "minecraft:gravel", "minecraft:sand", "minecraft:sandstone", "minecraft:clay", "minecraft:netherrack", "minecraft:soul_sand", "minecraft:end_stone",
						"BiomesOPlenty:rocks", "BiomesOPlenty:ashStone", "BiomesOPlenty:ash", "BiomesOPlenty:cragRock", "BiomesOPlenty:driedDirt", "BiomesOPlenty:hardDirt", "BiomesOPlenty:hardSand", "BiomesOPlenty:mud", "BiomesOPlenty:newBopDirt", "BiomesOPlenty:newBopGrass", "BiomesOPlenty:bopGrass", "BiomesOPlenty:originGrass", "BiomesOPlenty:overgrownNetherrack",
						"Botania:stone", "Botania:biomeStoneA", "divinerpg:twilightStone", "divinerpg:frozenStone", "divinerpg:frozenDirt", "divinerpg:frozenGrass", "divinerpg:edenDirt", "divinerpg:edenGrass", "divinerpg:wildwoodDirt", "divinerpg:wildwoodGrass", "divinerpg:apalachiaDirt", "divinerpg:apalachiaGrass", "divinerpg:skythernDirt", "divinerpg:skythernGrass", "divinerpg:mortumDirt", "divinerpg:mortumGrass", "divinerpg:arcaniteDirt", "divinerpg:arcaniteGrass", "divinerpg:dreamStone", "divinerpg:dreamDirt", "divinerpg:dreamGrass"},
						"Blocks the world is made of, mod:name or mod:name:metadata. Spells that destroy, lift or build with the ground work only on them").getStringList(),
				config.get(complexSpells, "junkBlocks", new String[]{"minecraft:stone", "minecraft:cobblestone", "minecraft:sand", "minecraft:gravel", "minecraft:netherrack", "minecraft:dirt",
						"BiomesOPlenty:rocks", "BiomesOPlenty:ashStone", "BiomesOPlenty:ash", "BiomesOPlenty:driedDirt", "BiomesOPlenty:hardDirt", "BiomesOPlenty:hardSand", "BiomesOPlenty:mud", "BiomesOPlenty:newBopDirt", "Botania:stone", "Botania:biomeStoneA",
						"divinerpg:twilightStone", "divinerpg:frozenDirt", "divinerpg:edenDirt", "divinerpg:wildwoodDirt", "divinerpg:apalachiaDirt", "divinerpg:skythernDirt", "divinerpg:mortumDirt", "divinerpg:arcaniteDirt", "divinerpg:dreamDirt"},
						"What the junk filter of the spell tool deletes when there is no chest with samples on the paradigm block").getStringList());
		SpellSettings.payWithHealth = config.get(complexSpells, "payWithHealth", false, "true: without enough LP the spell is cast anyway and hurts the caster, false: there is no spell").getBoolean();

		String lpCosts = "Lp Costs";
		AlchemicalWizardry.sigilAirCost = config.get(lpCosts, "Air Sigil", 50).getInt();
		AlchemicalWizardry.sigilBloodLightCost = config.get(lpCosts, "Sigil of the Blood Lamp", 10).getInt();
		AlchemicalWizardry.sigilHarvestCost = config.get(lpCosts, "Harvest Goddess Sigil", 500).getInt();
		AlchemicalWizardry.sigilLavaCost = config.get(lpCosts, "Lava Sigil", 1000).getInt();
		AlchemicalWizardry.sigilElementalAffinityCost = config.get(lpCosts, "Sigil of Elemental Affinity", 200).getInt();
		AlchemicalWizardry.sigilEnderSeveranceCost = config.get(lpCosts, "Sigil of Ender Severance", 200).getInt();
		AlchemicalWizardry.sigilGrowthCost = config.get(lpCosts, "Sigil of the Green Grove", 150).getInt();
		AlchemicalWizardry.sigilHasteCost = config.get(lpCosts, "Sigil of Haste", 250).getInt();
		AlchemicalWizardry.sigilMagnetismCost = config.get(lpCosts, "Sigil of Magnetism", 50).getInt();
		AlchemicalWizardry.sigilSuppressionCost = config.get(lpCosts, "Sigil of Suppression", 400).getInt();
		AlchemicalWizardry.sigilBridgeCost = config.get(lpCosts, "Sigil of the Phantom Bridge", 100).getInt();
		AlchemicalWizardry.sigilFastMinerCost = config.get(lpCosts, "Sigil of the Fast Miner", 100).getInt();
		AlchemicalWizardry.sigilWhirlwindCost = config.get(lpCosts, "Sigil of the Whirlwind", 250).getInt();
		AlchemicalWizardry.sigilCompressCost = config.get(lpCosts, "Sigil of Compression", 200).getInt();
		AlchemicalWizardry.sigilVoidCost = config.get(lpCosts, "Void Sigil", 50).getInt();
		AlchemicalWizardry.ritualDismantlerCost = Math.max(0, config.get(lpCosts, "Ritual Dismantler", 100, "LP for every ritual stone it takes down.").getInt(100));
		AlchemicalWizardry.sigilWaterCost = config.get(lpCosts, "Water Sigil", 100).getInt();

		config.addCustomCategoryComment(lpCosts, "For rituals, the first number indicates the activation cost while the second indicates the refresh cost");
		AlchemicalWizardry.ritualCostWater = config.get(lpCosts, "Ritual of the Full Spring", new int[]{500, 25}).getIntList();
		AlchemicalWizardry.ritualCostLava = config.get(lpCosts, "Serenade of the Nether", new int[]{10000, 500}).getIntList();
		AlchemicalWizardry.ritualCostGreenGrove = config.get(lpCosts, "Ritual of the Green Grove", new int[]{1000, 20}).getIntList();
		AlchemicalWizardry.ritualCostInterdiction = config.get(lpCosts, "Interdiction Ritual", new int[]{1000, 1}).getIntList();
		AlchemicalWizardry.ritualCostContainment = config.get(lpCosts, "Ritual of Containment", new int[]{2000, 1}).getIntList();
		AlchemicalWizardry.ritualCostBinding = config.get(lpCosts, "Ritual of Binding", new int[]{5000, 0}).getIntList();
		AlchemicalWizardry.ritualCostUnbinding = config.get(lpCosts, "Ritual of Unbinding", new int[]{30000, 0}).getIntList();
		AlchemicalWizardry.ritualCostHighJump = config.get(lpCosts, "Ritual of the High Jump", new int[]{1000, 5}).getIntList();
		AlchemicalWizardry.ritualCostMagnetism = config.get(lpCosts, "Ritual of Magnetism", new int[]{5000, 50}).getIntList();
		AlchemicalWizardry.ritualCostCrusher = config.get(lpCosts, "Ritual of the Crusher", new int[]{2500, 7}).getIntList();
		AlchemicalWizardry.ritualCostSpeed = config.get(lpCosts, "Ritual of Speed", new int[]{1000, 5}).getIntList();
		AlchemicalWizardry.ritualCostAnimalGrowth = config.get(lpCosts, "Ritual of the Shepherd", new int[]{10000, 2}).getIntList();
		AlchemicalWizardry.ritualCostSuffering = config.get(lpCosts, "Well of Suffering", new int[]{50000, 2}).getIntList();
		AlchemicalWizardry.ritualCostRegen = config.get(lpCosts, "Ritual of Regeneration", new int[]{25000, 20}).getIntList();
		AlchemicalWizardry.ritualCostFeatheredKnife = config.get(lpCosts, "Ritual of the Feathered Knife", new int[]{50000, 20}).getIntList();
		AlchemicalWizardry.ritualCostFeatheredEarth = config.get(lpCosts, "Ritual of the Feathered Earth", new int[]{100000, 0}).getIntList();
		AlchemicalWizardry.ritualCostGaia = config.get(lpCosts, "Gaia's Transformation", new int[]{1000000, 0}).getIntList();
		AlchemicalWizardry.ritualCostCondor = config.get(lpCosts, "Reverence of the Condor", new int[]{1000000, 0}).getIntList();
		AlchemicalWizardry.ritualCostFallingTower = config.get(lpCosts, "Mark of the Falling Tower", new int[]{1000000, 0}).getIntList();
		AlchemicalWizardry.ritualCostBalladOfAlchemy = config.get(lpCosts, "Ballad of Alchemy", new int[]{20000, 10}).getIntList();
		AlchemicalWizardry.ritualCostExpulsion = config.get(lpCosts, "Aura of Expulsion", new int[]{1000000, 1000}).getIntList();
		AlchemicalWizardry.ritualCostSuppression = config.get(lpCosts, "Dome of Suppression", new int[]{10000, 2}).getIntList();
		AlchemicalWizardry.ritualCostZephyr = config.get(lpCosts, "Call of the Zephyr", new int[]{25000, 5}).getIntList();
		AlchemicalWizardry.ritualCostHarvest = config.get(lpCosts, "Reap of the Harvest Moon", new int[]{20000, 20}).getIntList();
		AlchemicalWizardry.ritualCostConduit = config.get(lpCosts, "Cry of the Eternal Soul", new int[]{2000000, 0}).getIntList();
		AlchemicalWizardry.ritualCostEllipsoid = config.get(lpCosts, "Focus of the Ellipsoid", new int[]{25000, 0}).getIntList();
		AlchemicalWizardry.ritualCostEvaporation = config.get(lpCosts, "Song of Evaporation", new int[]{20000, 0}).getIntList();
		AlchemicalWizardry.ritualCostSpawnWard = config.get(lpCosts, "Ward of Sacrosanctity", new int[]{150000, 15}).getIntList();
		AlchemicalWizardry.ritualCostVeilOfEvil = config.get(lpCosts, "Veil of Evil", new int[]{150000, 20}).getIntList();
		AlchemicalWizardry.ritualCostFullStomach = config.get(lpCosts, "Requiem of the Satiated Stomach", new int[]{100000, 100}).getIntList();
		AlchemicalWizardry.ritualCostConvocation = config.get(lpCosts, "Convocation of the Damned", new int[]{15000000, 0}).getIntList();
		AlchemicalWizardry.ritualCostSymmetry = Arrays.copyOf(config.get(lpCosts, "Symmetry of the Omega (start, refresh, armour)", new int[]{2000000, 0, 13000000}, "The third number is taken only when a set of armour is made or gets another element.").getIntList(), 3);
		AlchemicalWizardry.ritualCostStalling = config.get(lpCosts, "Duet of the Fused Souls", new int[]{15000000, 5000}).getIntList();
		AlchemicalWizardry.ritualCostCrafting = config.get(lpCosts, "Rhythm of the Beating Anvil", new int[]{15000, 10}).getIntList();
		AlchemicalWizardry.ritualCostPhantomHands = config.get(lpCosts, "Orchestra of the Phantom Hands", new int[]{10000, 0}).getIntList();
		AlchemicalWizardry.ritualCostSphereIsland = config.get(lpCosts, "Blood of the New Moon", new int[]{10000, 0}).getIntList();

		AlchemicalWizardry.ritualWeakCostNight = config.get(lpCosts, "[Weak Ritual] Night", 5000).getInt();
		AlchemicalWizardry.ritualWeakCostResistance = config.get(lpCosts, "[Weak Ritual] Resistance", 5000).getInt();
		AlchemicalWizardry.ritualWeakCostThunderstorm = config.get(lpCosts, "[Weak Ritual] Thunderstorm", 5000).getInt();
		AlchemicalWizardry.ritualWeakCostZombie = config.get(lpCosts, "[Weak Ritual] Zombie", 5000).getInt();

		String ritualSettings = "Ritual Settings";
		RitualEffectItemRouting.maxDistance = config.get(ritualSettings, "Phantom Hands distance", 128, "How far from the ritual a routing focus may point, in blocks").getInt();
		RitualEffectEllipsoid.maxRadius = config.get(ritualSettings, "Ellipsoid radius", 32, "The largest radius of the Focus of the Ellipsoid, in blocks").getInt();
		RitualEffectFlight.flightForEveryone = config.get(ritualSettings, "Condor flight for everyone", true, "Reverence of the Condor gives flight to every player around, false - only to the owner of the ritual").getBoolean(true);
		RitualEffectAnimalGrowth.maxAnimals = config.get(ritualSettings, "Shepherd animal limit", 40, "The Ritual of the Shepherd stops breeding when there are this many animals within 10 blocks, 0 - no limit").getInt();

		Side side = FMLCommonHandler.instance().getSide();
		if (side == Side.CLIENT)
		{
			RenderHelper.xOffset = config.get("ClientSettings", "AlchemyHUDxOffset", 50).getInt();
			RenderHelper.yOffset = config.get("ClientSettings", "AlchemyHUDyOffset", 2).getInt();
			RenderHelper.lpBarX = config.get("ClientSettings", "LPHUDxOffset", 12).getInt();
			RenderHelper.lpBarY = config.get("ClientSettings", "LPHUDyOffset", 75).getInt();
			AlchemicalWizardry.displayRitualAnimation = config.get("ClientSettings", "Display Ritual Animation", true).getBoolean(true);
		}

		config.save();
	}

	public static void set(String categoryName, String propertyName, String newValue)
	{
		config.load();
		if (config.getCategoryNames().contains(categoryName))
		{
			if (config.getCategory(categoryName).containsKey(propertyName))
			{
				config.getCategory(categoryName).get(propertyName).set(newValue);
			}
		}
		config.save();
	}

	public static void loadBlacklist()
	{
		AlchemicalWizardry.wellBlacklist = new ArrayList<Class>();
		for (Object o : EntityList.stringToClassMapping.entrySet())
		{
			Entry entry = (Entry) o;
			Class curClass = (Class) entry.getValue();
			boolean valid = EntityLivingBase.class.isAssignableFrom(curClass) && !Modifier.isAbstract(curClass.getModifiers());
			if (valid)
			{
				boolean blacklisted = config.get("wellOfSufferingBlackList", entry.getKey().toString(), false).getBoolean();
				if (blacklisted)
					AlchemicalWizardry.wellBlacklist.add(curClass);
			}

		}
		config.save();
	}

	public static void blacklistRituals()
	{
		if (AlchemicalWizardry.ritualDisabledWater) r("AW001Water");
		if (AlchemicalWizardry.ritualDisabledLava) r("AW002Lava");
		if (AlchemicalWizardry.ritualDisabledGreenGrove) r("AW003GreenGrove");
		if (AlchemicalWizardry.ritualDisabledInterdiction) r("AW004Interdiction");
		if (AlchemicalWizardry.ritualDisabledContainment) r("AW005Containment");
		if (AlchemicalWizardry.ritualDisabledBinding) r("AW006Binding");
		if (AlchemicalWizardry.ritualDisabledUnbinding) r("AW007Unbinding"); // "A medium dry martini, lemon peel. Shaken, not stirred."
		if (AlchemicalWizardry.ritualDisabledHighJump) r("AW008HighJump");
		if (AlchemicalWizardry.ritualDisabledMagnetism) r("AW009Magnetism");
		if (AlchemicalWizardry.ritualDisabledCrusher) r("AW010Crusher");
		if (AlchemicalWizardry.ritualDisabledSpeed) r("AW011Speed");
		if (AlchemicalWizardry.ritualDisabledAnimalGrowth) r("AW012AnimalGrowth");
		if (AlchemicalWizardry.ritualDisabledSuffering) r("AW013Suffering");
		if (AlchemicalWizardry.ritualDisabledRegen) r("AW014Regen");
		if (AlchemicalWizardry.ritualDisabledFeatheredKnife) r("AW015FeatheredKnife");
		if (AlchemicalWizardry.ritualDisabledFeatheredEarth) r("AW016FeatheredEarth");
		if (AlchemicalWizardry.ritualDisabledGaia) r("AW017Gaia");
		if (AlchemicalWizardry.ritualDisabledCondor) r("AW018Condor");
		if (AlchemicalWizardry.ritualDisabledFallingTower) r("AW019FallingTower");
		if (AlchemicalWizardry.ritualDisabledBalladOfAlchemy) r("AW020BalladOfAlchemy");
		if (AlchemicalWizardry.ritualDisabledExpulsion) r("AW021Expulsion");
		if (AlchemicalWizardry.ritualDisabledSuppression) r("AW022Suppression");
		if (AlchemicalWizardry.ritualDisabledZephyr) r("AW023Zephyr");
		if (AlchemicalWizardry.ritualDisabledHarvest) r("AW024Harvest");
		if (AlchemicalWizardry.ritualDisabledConduit) r("AW025Conduit");
		if (AlchemicalWizardry.ritualDisabledEllipsoid) r("AW026Ellipsoid");
		if (AlchemicalWizardry.ritualDisabledEvaporation) r("AW027Evaporation");
		if (AlchemicalWizardry.ritualDisabledSpawnWard) r("AW028SpawnWard");
		if (AlchemicalWizardry.ritualDisabledVeilOfEvil) r("AW029VeilOfEvil");
		if (AlchemicalWizardry.ritualDisabledFullStomach) r("AW030FullStomach");
		if (AlchemicalWizardry.ritualDisabledConvocation) r("AW031Convocation");
		if (AlchemicalWizardry.ritualDisabledSymmetry) r("AW032Symmetry");
		if (AlchemicalWizardry.ritualDisabledStalling) r("AW033Stalling");
		if (AlchemicalWizardry.ritualDisabledCrafting) r("AW034Crafting");
		if (AlchemicalWizardry.ritualDisabledPhantomHands) r("AW035PhantomHands");
		if (AlchemicalWizardry.ritualDisabledSphereIsland) r("AW036SphereIsland");
	}

	private static void r(String ritualID)
	{
		Rituals.ritualMap.remove(ritualID);
		Rituals.keyList.remove(ritualID);
	}

	private static void buildTeleposerBlacklist() {
		
	        // Make sure it's empty before setting the blacklist.
        	// Otherwise, reloading the config while in-game will duplicate the list.
        	AlchemicalWizardryEventHooks.teleposerBlacklist.clear();
		
		for (String blockSet : BloodMagicConfiguration.teleposerBlacklist) {
			String[] blockData = blockSet.split(":");

			Block block = GameRegistry.findBlock(blockData[0], blockData[1]);
			int meta = 0;

			// If the block follows full syntax: modid:blockname:meta
			if (blockData.length == 3) {
				// Check if it's an int, if so, parse it. If not, set meta to 0 to avoid crashing.
				if (isInteger(blockData[2]))
					meta = Integer.parseInt(blockData[2]);
				else if (blockData[2].equals("*"))
					meta = OreDictionary.WILDCARD_VALUE;
				else
					meta = 0;
			}

			AlchemicalWizardryEventHooks.teleposerBlacklist.add(new BlockStack(block, meta));
		}
	}

	private static boolean isInteger(String s) {
		try {
			Integer.parseInt(s);
		} catch(NumberFormatException e) {
			return false;
		} catch(NullPointerException e) {
			return false;
		}
		// only got here if we didn't return false
		return true;
	}
}
