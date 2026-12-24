package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool;

import WayofTime.alchemicalWizardry.api.items.ItemSpellMultiTool;
import WayofTime.alchemicalWizardry.api.spell.IDigAreaEffect;
import WayofTime.alchemicalWizardry.api.spell.SpellParadigmTool;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class DigAreaEffect implements IDigAreaEffect
{
    protected int powerUpgrades;
    protected int potencyUpgrades;
    protected int costUpgrades;
    /** LP for every block. */
    protected double price;
    private SpellParadigmTool paradigm;

    public DigAreaEffect(int power, int potency, int cost)
    {
        this.powerUpgrades = power;
        this.potencyUpgrades = potency;
        this.costUpgrades = cost;
    }

    @Override
    public int digSurroundingArea(ItemStack container, World world, EntityPlayer player, MovingObjectPosition blockPos, String usedToolClass, float blockHardness, int harvestLvl, ItemSpellMultiTool itemTool)
    {
        if (!blockPos.typeOfHit.equals(MovingObjectPosition.MovingObjectType.BLOCK))
        {
            return 0;
        }

        int x = blockPos.blockX;
        int y = blockPos.blockY;
        int z = blockPos.blockZ;

        for (int xPos = x - 1; xPos <= x + 1; xPos++)
        {
            for (int yPos = y - 1; yPos <= y + 1; yPos++)
            {
                for (int zPos = z - 1; zPos <= z + 1; zPos++)
                {
                    this.breakBlock(container, world, player, blockHardness, xPos, yPos, zPos, itemTool);
                }
            }
        }

        return 0;
    }

    public void breakBlock(ItemStack container, World world, EntityPlayer player, float blockHardness, int x, int y, int z, ItemSpellMultiTool itemTool)
    {
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        float hardness = block.getBlockHardness(world, x, y, z);

        if (block.isAir(world, x, y, z) || SpellHelper.isBlockFluid(block) || hardness < 0 || hardness - this.getHardnessDifference() > blockHardness || !itemTool.isStrongEnough(container, block, meta))
        {
            return;
        }

        if (player.capabilities.isCreativeMode)
        {
            if (SpellGuard.mayChange(world, x, y, z))
            {
                world.setBlockToAir(x, y, z);
                world.func_147479_m(x, y, z);
            }
        } else if (itemTool.isEffective(container, block, meta) && SpellGuard.mayChange(world, x, y, z, this.price))
        {
            SpellGuard.keepDrops(this.getParadigm(container, itemTool).handleItemList(container, itemTool.harvest(container, world, player, x, y, z)));
        }
    }

    /** Read from the item once for the whole area. */
    private SpellParadigmTool getParadigm(ItemStack container, ItemSpellMultiTool itemTool)
    {
        if (this.paradigm == null)
        {
            this.paradigm = itemTool.loadParadigmFromStack(container);
        }
        return this.paradigm;
    }

    public float getHardnessDifference()
    {
        return 1.5f;
    }
}
