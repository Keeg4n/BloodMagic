package WayofTime.alchemicalWizardry.common.summoning.meteor;

import net.minecraft.item.ItemStack;

public class MeteorParadigmComponent
{
    public String oreDictName;
    public int chance;
    private boolean isSearched;
    private ItemStack block;

    public MeteorParadigmComponent(String dictName, int chance)
    {
        this.oreDictName = dictName;
        this.chance = chance;
    }

    public boolean isValidBlockParadigm()
    {
        return this.getValidBlockParadigm() != null;
    }

    public String getOreDictName()
    {
        return this.oreDictName;
    }

    public int getChance()
    {
        return this.chance;
    }

    /** Looked up once, all blocks are known when a meteor falls. */
    public ItemStack getValidBlockParadigm()
    {
        if (!this.isSearched)
        {
            this.isSearched = true;
            this.block = MeteorNames.findBlock(this.oreDictName);
        }
        return this.block;
    }
}
