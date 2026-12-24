package WayofTime.alchemicalWizardry.common;

import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.ModItems;
import WayofTime.alchemicalWizardry.common.protection.ClaimGuard;
import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.FillBucketEvent;

public class LifeBucketHandler
{
    @SubscribeEvent
    public void onBucketFill(FillBucketEvent event)
    {
        if (event.current.getItem() != Items.bucket)
            return;

        MovingObjectPosition pos = event.target;

        if (pos == null || !isLifeEssenceSource(event.world, pos))
            return;

        // refused is cancelled: the vanilla bucket must not try the same block again
        if (!event.entityPlayer.canPlayerEdit(pos.blockX, pos.blockY, pos.blockZ, pos.sideHit, event.current) || !ClaimGuard.canBreak(event.entityPlayer, event.world, pos.blockX, pos.blockY, pos.blockZ))
        {
            event.world.markBlockForUpdate(pos.blockX, pos.blockY, pos.blockZ);
            event.setCanceled(true);
            return;
        }

        ItemStack result = fillCustomBucket(event.world, pos);

        event.result = result;
        event.setResult(Result.ALLOW);
    }

    private boolean isLifeEssenceSource(World world, MovingObjectPosition pos)
    {
        Block block = world.getBlock(pos.blockX, pos.blockY, pos.blockZ);

        return block != null && block.equals(ModBlocks.blockLifeEssence) && world.getBlockMetadata(pos.blockX, pos.blockY, pos.blockZ) == 0;
    }

    public ItemStack fillCustomBucket(World world, MovingObjectPosition pos)
    {
        if (isLifeEssenceSource(world, pos))
        {
            world.setBlockToAir(pos.blockX, pos.blockY, pos.blockZ);
            return new ItemStack(ModItems.bucketLife);
        } else
        {
            return null;
        }
    }
}