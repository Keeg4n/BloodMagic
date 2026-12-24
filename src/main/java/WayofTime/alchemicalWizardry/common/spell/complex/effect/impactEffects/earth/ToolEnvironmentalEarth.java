package WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.earth;

import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.api.protection.Cooldown;
import WayofTime.alchemicalWizardry.api.items.ItemSpellMultiTool;
import WayofTime.alchemicalWizardry.api.spell.SpellLevels;
import WayofTime.alchemicalWizardry.api.protection.SpellGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.impactEffects.tool.DigAreaEffect;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ToolEnvironmentalEarth extends DigAreaEffect
{
    public ToolEnvironmentalEarth(int power, int potency, int cost)
    {
        super(power, potency, cost);
    }

    @Override
    public int digSurroundingArea(ItemStack container, World world, EntityPlayer player, MovingObjectPosition blockPos, String usedToolClass, float blockHardness, int harvestLvl, ItemSpellMultiTool itemTool)
    {
        int radius = SpellLevels.pick(this.powerUpgrades, 0, 1, 2, 4);
        this.price = SpellLevels.price(5, this.costUpgrades);

        if (!SpellGuard.charge(this.price) || radius == 0 || !blockPos.typeOfHit.equals(MovingObjectPosition.MovingObjectType.BLOCK) || !Cooldown.AREA_DIG.tryStart(player, 10))
        {
            return 0;
        }

        int x = blockPos.blockX;
        int y = blockPos.blockY;
        int z = blockPos.blockZ;
        ForgeDirection side = ForgeDirection.getOrientation(blockPos.sideHit);

        //The cube starts at the hit side and goes inwards
        int centreX = x - side.offsetX * radius;
        int centreY = y - side.offsetY * radius;
        int centreZ = z - side.offsetZ * radius;

        //Digging forwards the floor stays whole: the cube stands on the level of the feet
        int feet = MathHelper.floor_double(player.boundingBox.minY + 0.01);
        if (side.offsetY == 0 && y >= feet)
        {
            centreY = Math.max(centreY, feet + radius);
        }

        for (int[] at : SpellArea.nearestFirst(radius, -radius, radius))
        {
            int blockX = centreX + at[0];
            int blockY = centreY + at[1];
            int blockZ = centreZ + at[2];
            if (blockX != x || blockY != y || blockZ != z)
            {
                this.breakBlock(container, world, player, blockHardness, blockX, blockY, blockZ, itemTool);
            }
        }
        return 0;
    }
}
