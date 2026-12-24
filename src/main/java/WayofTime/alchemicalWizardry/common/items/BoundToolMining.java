package WayofTime.alchemicalWizardry.common.items;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.api.spell.APISpellHelper;
import WayofTime.alchemicalWizardry.common.ItemType;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Multiset;

/** The right click of the bound pickaxe, axe and shovel: everything the tool digs well in a cube around the player. */
public final class BoundToolMining
{
    private static final int RANGE = 5;

    private BoundToolMining()
    {
    }

    /**
     * @param minY   lowest layer of the cube relative to the player
     * @param leaves true if the tool takes leaves too
     * @param cost   LP for the whole cube, taken when the first block is allowed to go
     */
    public static void mineAround(ItemStack tool, World world, EntityPlayer player, int minY, boolean leaves, int cost)
    {
        Vec3 blockVec = SpellHelper.getEntityBlockVector(player);
        int posX = (int) (blockVec.xCoord);
        int posY = (int) (blockVec.yCoord);
        int posZ = (int) (blockVec.zCoord);
        boolean silkTouch = EnchantmentHelper.getSilkTouchModifier(player);
        int fortuneLvl = EnchantmentHelper.getFortuneModifier(player);

        HashMultiset<ItemType> dropMultiset = HashMultiset.create();
        boolean paid = false;

        try
        {
            for (int x = posX - RANGE; x <= posX + RANGE; x++)
            {
                for (int y = posY + minY; y <= posY + minY + 2 * RANGE; y++)
                {
                    for (int z = posZ - RANGE; z <= posZ + RANGE; z++)
                    {
                        Block block = world.getBlock(x, y, z);

                        if (block == null || block.isAir(world, x, y, z) || block.getBlockHardness(world, x, y, z) < 0)
                        {
                            continue;
                        }

                        if (tool.getItem().func_150893_a(tool, block) <= 1.1f && !(leaves && block instanceof BlockLeavesBase))
                        {
                            continue;
                        }

                        if (ClaimGuard.canBreak(player, world, x, y, z))
                        {
                            if (!paid && !EnergyItems.syphonBatteries(tool, player, cost))
                            {
                                return;
                            }
                            paid = true;

                            collectDrops(dropMultiset, world, player, block, x, y, z, silkTouch, fortuneLvl);
                            world.setBlockToAir(x, y, z);
                        }
                    }
                }
            }
        } finally
        {
            //Whatever goes wrong with one block, the player gets the drops of the blocks that are already gone
            dropMultisetStacks(dropMultiset, world, posX, posY + player.getEyeHeight(), posZ);
        }
    }

    private static void collectDrops(Multiset<ItemType> dropMultiset, World world, EntityPlayer player, Block block, int x, int y, int z, boolean silkTouch, int fortuneLvl)
    {
        int meta = world.getBlockMetadata(x, y, z);

        if (silkTouch && block.canSilkHarvest(world, player, x, y, z, meta))
        {
            ItemStack stack = APISpellHelper.createStackedBlock(block, meta);

            if (stack != null)
            {
                dropMultiset.add(ItemType.fromStack(stack), stack.stackSize);
                return;
            }
        }

        List<ItemStack> itemDropList = block.getDrops(world, x, y, z, meta, fortuneLvl);

        if (itemDropList != null)
        {
            for (ItemStack stack : itemDropList)
            {
                ItemType type = ItemType.fromStack(stack);

                if (type != null && stack.stackSize > 0)
                {
                    dropMultiset.add(type, stack.stackSize);
                }
            }
        }
    }

    public static void dropMultisetStacks(Multiset<ItemType> dropMultiset, World world, double x, double y, double z)
    {
        for (Multiset.Entry<ItemType> entry : dropMultiset.entrySet())
        {
            int count = entry.getCount();
            ItemType type = entry.getElement();
            int maxStackSize = Math.max(1, type.item.getItemStackLimit(type.createStack(1)));

            //Drop in groups of maximum size
            while (count > 0)
            {
                int size = Math.min(count, maxStackSize);
                world.spawnEntityInWorld(new EntityItem(world, x, y, z, type.createStack(size)));
                count -= size;
            }
        }
    }
}
