package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.CubeAhead;
import WayofTime.alchemicalWizardry.api.protection.Cooldown;
import WayofTime.alchemicalWizardry.api.items.ItemSpellMultiTool;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.DigAreaEffect;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ToolEnvironmentalEarth extends DigAreaEffect
{
    public ToolEnvironmentalEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public int digSurroundingArea(ItemStack container, World world, EntityPlayer player, MovingObjectPosition blockPos, String usedToolClass, float blockHardness, int harvestLvl, ItemSpellMultiTool itemTool)
    {
        int radius = SpellLevels.pick(this.powerUpgrades, 0, 1, 1, 2);
        this.price = SpellLevels.price(5, this.costUpgrades);

        if (!SpellGuard.charge(this.price) || radius == 0 || !blockPos.typeOfHit.equals(MovingObjectPosition.MovingObjectType.BLOCK) || !Cooldown.AREA_DIG.tryStart(player, 10))
        {
            return 0;
        }

        int depth = SpellLevels.pick(this.powerUpgrades, 1, 1, 3, 5);
        CubeAhead cube = new CubeAhead(player, blockPos, radius);
        for (int[] at : SpellArea.nearestFirst(radius, -radius, radius))
        {
            int x = cube.x + at[0];
            int y = cube.y + at[1];
            int z = cube.z + at[2];
            if (cube.getDepth(at) < depth && (x != blockPos.blockX || y != blockPos.blockY || z != blockPos.blockZ))
            {
                this.breakBlock(container, world, player, blockHardness, x, y, z, itemTool);
            }
        }

        return 0;
    }
}
