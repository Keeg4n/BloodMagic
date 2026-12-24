package WayofTime.alchemicalWizardry.api.protection;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** What one cast of a spell or one use of a tool has dug out, merged into full stacks. */
public final class DropPile
{
    private final List<ItemStack> stacks = new ArrayList<ItemStack>();
    private boolean magnet;

    /** The drops go to the player instead of the ground. */
    public void useMagnet()
    {
        this.magnet = true;
    }

    public void add(List<ItemStack> items)
    {
        if (items == null)
        {
            return;
        }
        for (ItemStack item : items)
        {
            if (item != null && item.getItem() != null && item.stackSize > 0)
            {
                this.add(item.copy());
            }
        }
    }

    private void add(ItemStack item)
    {
        for (ItemStack kept : this.stacks)
        {
            if (kept.isItemEqual(item) && ItemStack.areItemStackTagsEqual(kept, item))
            {
                int moved = Math.min(Math.max(0, kept.getMaxStackSize() - kept.stackSize), item.stackSize);
                kept.stackSize += moved;
                item.stackSize -= moved;
            }
            if (item.stackSize <= 0)
            {
                return;
            }
        }
        this.stacks.add(item);
    }

    public void give(EntityPlayer player, World world, double x, double y, double z)
    {
        for (ItemStack stack : this.stacks)
        {
            EntityItem item = new EntityItem(world, x, y, z, stack);
            item.delayBeforeCanPickup = 10;
            world.spawnEntityInWorld(item);
            if (this.magnet)
            {
                SpellGuard.pullItem(player, item);
            }
        }
        this.stacks.clear();
    }
}
