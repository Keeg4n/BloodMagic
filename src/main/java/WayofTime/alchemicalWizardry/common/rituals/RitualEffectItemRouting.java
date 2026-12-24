package WayofTime.alchemicalWizardry.common.rituals;

import java.util.ArrayList;
import java.util.List;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.api.RoutingFocusParadigm;
import WayofTime.alchemicalWizardry.api.RoutingFocusPosAndFacing;
import WayofTime.alchemicalWizardry.api.rituals.IMasterRitualStone;
import WayofTime.alchemicalWizardry.api.rituals.RitualComponent;
import WayofTime.alchemicalWizardry.api.rituals.RitualEffect;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.items.routing.InputRoutingFocus;
import WayofTime.alchemicalWizardry.common.items.routing.OutputRoutingFocus;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;

public class RitualEffectItemRouting extends RitualEffect
{
    /** How far from the ritual a focus may point, in blocks. */
    public static int maxDistance = 128;

    @Override
    public void performEffect(IMasterRitualStone ritualStone)
    {
        String owner = ritualStone.getOwner();
        World world = ritualStone.getWorld();
        int x = ritualStone.getXCoord();
        int y = ritualStone.getYCoord();
        int z = ritualStone.getZCoord();

        if (world.getTotalWorldTime() % 20 != 0)
        {
            return;
        }

        EntityPlayer player = RitualAccess.owner(ritualStone);

        List<IInventory> outputList = new ArrayList<IInventory>();
        List<IInventory> inputList = new ArrayList<IInventory>();
        for (int i = 0; i < 4; i++)
        {
            Int3 outputPos = this.getOutputBufferChestLocation(i);
            IInventory outputInv = RitualAccess.inventory(player, world, x + outputPos.xCoord, y + outputPos.yCoord, z + outputPos.zCoord);
            if (outputInv != null)
            {
                outputList.add(outputInv);
            }

            Int3 inputPos = this.getInputBufferChestLocation(i);
            IInventory inputInv = RitualAccess.inventory(player, world, x + inputPos.xCoord, y + inputPos.yCoord, z + inputPos.zCoord);
            if (inputInv != null)
            {
                inputList.add(inputInv);
            }
        }

        if (outputList.isEmpty() || inputList.isEmpty())
        {
            return;
        }

        if (SoulNetworkHandler.getCurrentEssence(owner) < this.getCostPerRefresh())
        {
            SoulNetworkHandler.causeNauseaToPlayer(owner);
            return;
        }

        List<RoutingFocusPosAndFacing> sources = new ArrayList<RoutingFocusPosAndFacing>();
        for (IInventory inputInv : inputList)
        {
            for (int i = 0; i < inputInv.getSizeInventory(); i++)
            {
                ItemStack stack = inputInv.getStackInSlot(i);
                if (stack != null && stack.getItem() instanceof InputRoutingFocus)
                {
                    sources.add(((InputRoutingFocus) stack.getItem()).getPosAndFacing(stack));
                }
            }
        }

        boolean moved = false;
        for (IInventory outputFocusInventory : outputList)
        {
            RoutingFocusParadigm parad = new RoutingFocusParadigm();
            boolean lastItemWasFocus = true;

            for (int j = 0; j < outputFocusInventory.getSizeInventory(); j++)
            {
                ItemStack keyStack = outputFocusInventory.getStackInSlot(j);
                if (keyStack == null)
                {
                    continue;
                }

                if (keyStack.getItem() instanceof OutputRoutingFocus)
                {
                    if (!lastItemWasFocus)
                    {
                        parad.clear();
                    }

                    OutputRoutingFocus outputFocus = (OutputRoutingFocus) keyStack.getItem();
                    parad.addRoutingFocusPosAndFacing(outputFocus.getPosAndFacing(keyStack));
                    parad.addLogic(outputFocus.getLogic(keyStack));
                    lastItemWasFocus = true;
                    continue;
                }

                lastItemWasFocus = false;

                for (RoutingFocusPosAndFacing target : parad.locationList)
                {
                    IInventory targetInv = this.getLinkedInventory(ritualStone, player, target);
                    if (targetInv == null)
                    {
                        continue;
                    }

                    for (RoutingFocusPosAndFacing source : sources)
                    {
                        IInventory sourceInv = this.getLinkedInventory(ritualStone, player, source);
                        if (sourceInv != null && sourceInv != targetInv)
                        {
                            moved |= this.moveItems(parad, keyStack, sourceInv, source.facing, targetInv, target.facing);
                        }
                    }
                }
            }
        }

        if (moved)
        {
            SoulNetworkHandler.syphonFromNetwork(owner, this.getCostPerRefresh());
        }
    }

    /**
     * The inventory a focus points at. The coordinates in a focus can be anything and the claims can change after it was set, so the owner's
     * right to open the inventory is asked on every run.
     */
    private IInventory getLinkedInventory(IMasterRitualStone ritualStone, EntityPlayer player, RoutingFocusPosAndFacing focus)
    {
        if (focus == null)
        {
            return null;
        }

        Int3 pos = focus.location;
        if (Math.abs((long) pos.xCoord - ritualStone.getXCoord()) > maxDistance || Math.abs((long) pos.zCoord - ritualStone.getZCoord()) > maxDistance)
        {
            return null;
        }

        return RitualAccess.inventory(player, ritualStone.getWorld(), pos.xCoord, pos.yCoord, pos.zCoord);
    }

    private boolean moveItems(RoutingFocusParadigm parad, ItemStack keyStack, IInventory source, ForgeDirection sourceSide, IInventory target, ForgeDirection targetSide)
    {
        ISidedInventory sided = source instanceof ISidedInventory ? (ISidedInventory) source : null;
        int[] slots = sided == null ? null : sided.getAccessibleSlotsFromSide(sourceSide.ordinal());
        int amount = sided == null ? source.getSizeInventory() : slots.length;
        boolean moved = false;

        for (int i = 0; i < amount; i++)
        {
            int slot = sided == null ? i : slots[i];
            ItemStack stack = source.getStackInSlot(slot);
            if (stack == null || (sided != null && !sided.canExtractItem(slot, stack, sourceSide.ordinal())) || !parad.doesItemMatch(keyStack, stack))
            {
                continue;
            }

            int size = stack.stackSize;
            // the stack itself is given, not a copy: both blocks can open the same storage
            ItemStack rest;
            if (parad.maximumAmount <= 0)
            {
                rest = SpellHelper.insertStackIntoInventory(stack, target, targetSide);
            } else
            {
                rest = SpellHelper.insertStackIntoInventory(stack, target, targetSide, parad.maximumAmount);
            }

            if (rest.stackSize < size)
            {
                source.setInventorySlotContents(slot, rest.stackSize <= 0 ? null : rest);
                source.markDirty();
                target.markDirty();
                moved = true;
            }
        }

        return moved;
    }

    public Int3 getInputBufferChestLocation(int number)
    {
    	switch(number)
    	{
    	case 0:
    		return new Int3(1, 0, 0);
    	case 1:
    		return new Int3(-1, 0, 0);
    	case 2:
    		return new Int3(0, 0, 1);
    	case 3:
    		return new Int3(0, 0, -1);
    	}
    	return new Int3(0, 0, 0);
    }
    
    public Int3 getOutputBufferChestLocation(int number)
    {
    	switch(number)
    	{
    	case 0:
    		return new Int3(2, 0, 2);
    	case 1:
    		return new Int3(-2, 0, 2);
    	case 2:
    		return new Int3(2, 0, -2);
    	case 3:
    		return new Int3(-2, 0, -2);
    	}
    	return new Int3(0, 0, 0);
    }

    @Override
    public int getCostPerRefresh()
    {
        return AlchemicalWizardry.ritualCostPhantomHands[1];
    }

    @Override
    public List<RitualComponent> getRitualComponentList()
    {
        ArrayList<RitualComponent> omegaRitual = new ArrayList();
        
        this.addCornerRunes(omegaRitual, 1, 0, RitualComponent.BLANK);
        this.addOffsetRunes(omegaRitual, 2, 1, 0, RitualComponent.FIRE);
        this.addParallelRunes(omegaRitual, 4, 0, RitualComponent.WATER);
        this.addParallelRunes(omegaRitual, 5, 0, RitualComponent.EARTH);
        this.addCornerRunes(omegaRitual, 4, 0, RitualComponent.WATER);

        return omegaRitual;
    }
    
    
}
