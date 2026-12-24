package WayofTime.alchemicalWizardry.common.omega;

public class OmegaStructureParameters 
{
	public final int stability;
	public final int enchantability;
	public final int enchantmentLevel;
	/** Blocks of the stability glyph around the room, for the flight of the armour. */
	public final int stabilityGlyphs;
	
	public OmegaStructureParameters(int stability, int enchantability, int enchantmentLevel, int stabilityGlyphs)
	{
		this.stability = stability;
		this.enchantability = enchantability;
		this.enchantmentLevel = enchantmentLevel;
		this.stabilityGlyphs = stabilityGlyphs;
	}
}
