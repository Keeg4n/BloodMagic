package WayofTime.alchemicalWizardry.common.items;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.api.protection.Cooldown;
import WayofTime.alchemicalWizardry.api.protection.DropPile;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.spell.APISpellHelper;
import WayofTime.alchemicalWizardry.api.spell.SpellArea;
import WayofTime.alchemicalWizardry.common.items.armour.BloodPackLink;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.CubeAhead;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;

/**
 * The right click of the bound pickaxe, axe and shovel: everything the tool digs well in a cube around the player, or with the upgrade of
 * the air in a cube where the player looks. The best orb of the owner
 * decides about the size, every block is paid.
 */
public final class BoundToolMining
{
    private static final int COOLDOWN = 20;
    /** How far away the upgrade of the air digs. */
    private static final double AIR_REACH = 16;
    private static final int LP_PER_SMELTED_ITEM = 10;
    /** After so many refused blocks the tool stops asking: every question is an event for the region plugins. */
    private static final int MAX_REFUSALS = 128;

    private final ItemStack tool;
    private final World world;
    private final EntityPlayer player;
    private final boolean leaves;
    private final BoundToolUpgrade upgrade;
    private final DropPile drops = new DropPile();
    private int lpLeft;
    private int lpSpent;
    /** The part of the price that went for the blocks this tool is made for. */
    private int lpForOwnBlocks;
    private int refusalsLeft = MAX_REFUSALS;

    private BoundToolMining(ItemStack tool, World world, EntityPlayer player, boolean leaves)
    {
        this.tool = tool;
        this.world = world;
        this.player = player;
        this.leaves = leaves;
        this.upgrade = BoundToolUpgrade.of(tool);
        this.lpLeft = player.capabilities.isCreativeMode ? Integer.MAX_VALUE : SoulNetworkHandler.getCurrentEssence(SoulNetworkHandler.getOwnerName(tool));
    }

    /**
     * @param below  true if the player stands in the middle of the cube, false if on its floor
     * @param leaves true if the tool takes leaves too
     */
    public static void mineAround(ItemStack tool, World world, EntityPlayer player, boolean below, boolean leaves)
    {
        int radius = getRadius(tool);
        if (radius == 0)
        {
            player.addChatMessage(new ChatComponentTranslation("message.boundtool.orb"));
            return;
        }

        MovingObjectPosition target = null;
        if (BoundToolUpgrade.of(tool) == BoundToolUpgrade.AIR)
        {
            target = APISpellHelper.raytraceFromEntity(world, player, false, AIR_REACH);
            if (target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK)
            {
                return;
            }
        }
        if (!Cooldown.BOUND_TOOL.tryStart(player, COOLDOWN))
        {
            return;
        }

        BoundToolMining mining = new BoundToolMining(tool, world, player, leaves);
        if (target != null)
        {
            CubeAhead cube = new CubeAhead(player, target, radius);
            mining.mine(cube.x, cube.y, cube.z, radius, -radius);
        } else
        {
            Vec3 centre = SpellHelper.getEntityBlockVector(player);
            mining.mine((int) centre.xCoord, (int) centre.yCoord, (int) centre.zCoord, radius, below ? -radius : 0);
        }
    }

    private static int getRadius(ItemStack tool)
    {
        int orb = SoulNetworkHandler.getCurrentMaxOrb(SoulNetworkHandler.getOwnerName(tool));
        if (orb >= 6 && BoundToolUpgrade.of(tool) == BoundToolUpgrade.EARTH)
        {
            return 5;
        }
        return Math.max(0, Math.min(orb, 6) - 3);
    }

    private void mine(int posX, int posY, int posZ, int radius, int minY)
    {
        try
        {
            for (int[] at : SpellArea.nearestFirst(-radius, radius, minY, minY + 2 * radius, -radius, radius))
            {
                if (this.refusalsLeft <= 0 || this.lpLeft < AlchemicalWizardry.boundToolCost)
                {
                    break;
                }
                this.mineBlock(posX + at[0], posY + at[1], posZ + at[2]);
            }
        } finally
        {
            //Whatever goes wrong with one block, the blocks that are already gone are paid and the player gets their drops
            SoulNetworkHandler.syphonPassively(this.tool, this.player, this.lpSpent);
            BloodPackLink.refund(this.player, this.lpForOwnBlocks);
            this.drops.give(this.player, this.world, this.player.posX, this.player.posY + this.player.getEyeHeight(), this.player.posZ);
        }
    }

    private void mineBlock(int x, int y, int z)
    {
        Block block = this.world.getBlock(x, y, z);
        boolean liquid = SpellHelper.isBlockFluid(block);
        if (liquid ? this.upgrade != BoundToolUpgrade.WATER : !this.isMinable(block, x, y, z))
        {
            return;
        }
        if (liquid ? !ClaimGuard.canPlace(this.player, this.world, x, y, z) : !ClaimGuard.canBreak(this.player, this.world, x, y, z))
        {
            this.refusalsLeft--;
            return;
        }

        this.payFor(block);
        if (!liquid)
        {
            this.collectDrops(block, x, y, z);
        }
        this.world.setBlockToAir(x, y, z);
    }

    private void payFor(Block block)
    {
        this.spend(AlchemicalWizardry.boundToolCost);
        if (BloodPackLink.isOwnMaterial(this.tool.getItem(), block.getMaterial()))
        {
            this.lpForOwnBlocks += AlchemicalWizardry.boundToolCost;
        }
    }

    private boolean isMinable(Block block, int x, int y, int z)
    {
        if (block.isAir(this.world, x, y, z) || block.getBlockHardness(this.world, x, y, z) < 0)
        {
            return false;
        }
        return this.tool.getItem().func_150893_a(this.tool, block) > 1.1f || this.leaves && block instanceof BlockLeavesBase;
    }

    private void collectDrops(Block block, int x, int y, int z)
    {
        boolean silkTouch = EnchantmentHelper.getSilkTouchModifier(this.player);
        int fortune = EnchantmentHelper.getFortuneModifier(this.player);
        List<ItemStack> items = APISpellHelper.getItemsFromBlock(this.world, block, x, y, z, this.world.getBlockMetadata(x, y, z), silkTouch, fortune);
        this.drops.add(this.upgrade == BoundToolUpgrade.FIRE ? this.smelt(items) : items);
    }

    private List<ItemStack> smelt(List<ItemStack> items)
    {
        List<ItemStack> result = new ArrayList<ItemStack>();
        for (ItemStack item : items)
        {
            ItemStack smelted = SpellHelper.getSmelted(item);
            result.add(smelted != null && this.spend(LP_PER_SMELTED_ITEM * item.stackSize) ? smelted : item);
        }
        return result;
    }

    /** False if the network has not so much. Everything is taken from it at the end at once. */
    private boolean spend(int lp)
    {
        if (this.lpLeft < lp)
        {
            return false;
        }
        this.lpLeft -= lp;
        this.lpSpent += lp;
        return true;
    }
}
