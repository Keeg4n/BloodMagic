package WayofTime.alchemicalWizardry.common.rituals;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import WayofTime.alchemicalWizardry.api.Int3;
import WayofTime.alchemicalWizardry.api.alchemy.energy.ReagentRegistry;
import WayofTime.alchemicalWizardry.api.rituals.IMasterRitualStone;
import WayofTime.alchemicalWizardry.api.rituals.RitualComponent;
import WayofTime.alchemicalWizardry.api.rituals.RitualEffect;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;

public class RitualEffectCrafting extends RitualEffect
{
    public static final boolean limitToSingleStack = true;
    public static final int potentiaDrain = 2;
    public static final int virtusDrain = 2;

    @Override
    public void performEffect(IMasterRitualStone ritualStone)
    {
        String owner = ritualStone.getOwner();
        World world = ritualStone.getWorld();
        int x = ritualStone.getXCoord();
        int y = ritualStone.getYCoord();
        int z = ritualStone.getZCoord();

        boolean hasPotentia = this.canDrainReagent(ritualStone, ReagentRegistry.potentiaReagent, potentiaDrain, false);

        if (world.getTotalWorldTime() % (hasPotentia ? 1 : 4) != 0)
        {
            return;
        }

        if (SoulNetworkHandler.getCurrentEssence(owner) < this.getCostPerRefresh())
        {
            SoulNetworkHandler.causeNauseaToPlayer(owner);
            return;
        }

        NBTTagCompound tag = ritualStone.getCustomRitualTag();

        if (tag == null)
        {
            ritualStone.setCustomRitualTag(new NBTTagCompound());
            tag = ritualStone.getCustomRitualTag();
        }

        int slotDesignation = tag.getInteger("slotDesignation");
        if (tag.getBoolean("didLastCraftFail"))
        {
            slotDesignation++;
            tag.setInteger("slotDesignation", slotDesignation);
            tag.setBoolean("didLastCraftFail", false);
        }

        int direction = ritualStone.getDirection();
        EntityPlayer player = RitualAccess.owner(ritualStone);
        InventoryCrafting grid = this.readTemplate(world, x, y, z, direction, slotDesignation, player);

        if (grid == null)
        {
            tag.setInteger("slotDesignation", 0);
            return;
        }

        IRecipe recipe = this.findRecipe(grid, world);
        ItemStack wanted = recipe != null ? recipe.getCraftingResult(grid) : CraftingManager.getInstance().findMatchingRecipe(grid, world);

        if (wanted == null)
        {
            tag.setBoolean("didLastCraftFail", true);
            return;
        }

        IInventory outputInv = null;
        List<IInventory> inputs = new ArrayList<IInventory>();

        for (int side = 1; side <= 4; side++)
        {
            Int3 pos = this.getChestPosition(side);
            IInventory inv = RitualAccess.inventory(player, world, x + pos.xCoord, y + pos.yCoord, z + pos.zCoord);
            if (side == direction)
            {
                outputInv = inv;
            } else if (inv != null)
            {
                inputs.add(inv);
            }
        }

        if (outputInv == null)
        {
            return;
        }

        if (this.canDrainReagent(ritualStone, ReagentRegistry.virtusReagent, virtusDrain, false))
        {
            inputs.add(outputInv);
        }

        // nothing is taken until every ingredient has its place and the result fits
        List<Ingredient> ingredients = this.reserve(grid, recipe, wanted, inputs, world);
        ItemStack result = null;
        if (ingredients != null)
        {
            result = recipe != null ? recipe.getCraftingResult(grid) : CraftingManager.getInstance().findMatchingRecipe(grid, world);
        }

        if (result == null || !SpellHelper.canInsertStackFullyIntoInventory(result, outputInv, ForgeDirection.DOWN, limitToSingleStack, result.getMaxStackSize()))
        {
            tag.setBoolean("didLastCraftFail", true);
            return;
        }

        result = result.copy();

        if (!this.takeAll(ingredients, world, x, y, z))
        {
            tag.setBoolean("didLastCraftFail", true);
            return;
        }

        SoulNetworkHandler.syphonFromNetwork(owner, this.getCostPerRefresh());

        RitualAccess.drop(world, x + 0.5, y + 1.5, z + 0.5, SpellHelper.insertStackIntoInventory(result, outputInv, ForgeDirection.DOWN));
        outputInv.markDirty();

        boolean usedOutput = false;
        for (Ingredient ingredient : ingredients)
        {
            usedOutput |= ingredient.inv == outputInv;
            this.returnContainer(ingredient, world, x, y, z);
        }

        if (usedOutput)
        {
            this.canDrainReagent(ritualStone, ReagentRegistry.virtusReagent, virtusDrain, true);
        }

        if (hasPotentia)
        {
            this.canDrainReagent(ritualStone, ReagentRegistry.potentiaReagent, potentiaDrain, true);
        }

        world.markBlockForUpdate(x, y - 1, z + 2);
        world.markBlockForUpdate(x, y - 1, z - 2);
        world.markBlockForUpdate(x + 2, y - 1, z);
        world.markBlockForUpdate(x - 2, y - 1, z);
    }

    /** One item of the recipe and the slot it is taken from. */
    private static class Ingredient
    {
        final IInventory inv;
        final int slot;
        final ItemStack stack;

        Ingredient(IInventory inv, int slot, ItemStack stack)
        {
            this.inv = inv;
            this.slot = slot;
            this.stack = stack;
        }
    }

    /** The recipe laid out in the given slot of the nine inventories above, null if they are empty. The grid holds copies. */
    private InventoryCrafting readTemplate(World world, int x, int y, int z, int direction, int slot, EntityPlayer player)
    {
        InventoryCrafting grid = new InventoryCrafting(new Container()
        {
            public boolean canInteractWith(EntityPlayer player)
            {
                return false;
            }
        }, 3, 3);
        boolean isEmpty = true;

        for (int i = 0; i < 9; i++)
        {
            Int3 pos = this.getSlotPositionForDirection(i, direction);
            IInventory inv = RitualAccess.inventory(player, world, x + pos.xCoord, y + pos.yCoord, z + pos.zCoord);
            ItemStack stack = inv == null || inv.getSizeInventory() <= slot ? null : inv.getStackInSlot(slot);
            if (stack != null && inv.isItemValidForSlot(slot, stack))
            {
                grid.setInventorySlotContents(i, copyOne(stack));
                isEmpty = false;
            }
        }

        return isEmpty ? null : grid;
    }

    private static ItemStack copyOne(ItemStack stack)
    {
        ItemStack copy = stack.copy();
        copy.stackSize = 1;
        return copy;
    }

    private IRecipe findRecipe(InventoryCrafting grid, World world)
    {
        for (Object recipe : CraftingManager.getInstance().getRecipeList())
        {
            if (((IRecipe) recipe).matches(grid, world))
            {
                return (IRecipe) recipe;
            }
        }

        // two damaged tools are repaired without a recipe
        return null;
    }

    /**
     * Finds an item for every cell of the grid and puts a copy of it there. The same item as in the template comes first, then anything that
     * leaves the recipe and its result as they are. Null if something is missing.
     */
    private List<Ingredient> reserve(InventoryCrafting grid, IRecipe recipe, ItemStack wanted, List<IInventory> inputs, World world)
    {
        List<Ingredient> found = new ArrayList<Ingredient>();
        // counted by stack, not by slot: two blocks can open the same storage
        Map<ItemStack, Integer> reserved = new IdentityHashMap<ItemStack, Integer>();

        for (int cell = 0; cell < grid.getSizeInventory(); cell++)
        {
            if (grid.getStackInSlot(cell) == null)
            {
                continue;
            }

            Ingredient ingredient = this.findIngredient(grid, cell, null, wanted, inputs, reserved, world);
            if (ingredient == null && recipe != null)
            {
                ingredient = this.findIngredient(grid, cell, recipe, wanted, inputs, reserved, world);
            }

            if (ingredient == null)
            {
                return null;
            }

            found.add(ingredient);
        }

        return found;
    }

    /** With a recipe looks for a replacement, without one for exactly the item in the cell. */
    private Ingredient findIngredient(InventoryCrafting grid, int cell, IRecipe recipe, ItemStack wanted, List<IInventory> inputs, Map<ItemStack, Integer> reserved, World world)
    {
        ItemStack template = grid.getStackInSlot(cell);

        for (IInventory inv : inputs)
        {
            for (int slot = 0; slot < inv.getSizeInventory(); slot++)
            {
                ItemStack stack = inv.getStackInSlot(slot);
                if (stack == null || stack.getItem() == null)
                {
                    continue;
                }

                int taken = reserved.containsKey(stack) ? reserved.get(stack) : 0;
                if (stack.stackSize > taken && inv.isItemValidForSlot(slot, stack) && canExtract(inv, slot, stack) && fits(grid, cell, template, recipe, wanted, stack, world))
                {
                    reserved.put(stack, taken + 1);
                    return new Ingredient(inv, slot, copyOne(stack));
                }
            }
        }

        grid.setInventorySlotContents(cell, template);
        return null;
    }

    /** Without a recipe the item has to be the same, otherwise the recipe has to give the same result with it. */
    private static boolean fits(InventoryCrafting grid, int cell, ItemStack template, IRecipe recipe, ItemStack wanted, ItemStack stack, World world)
    {
        if (recipe == null)
        {
            return stack.isItemEqual(template) && ItemStack.areItemStackTagsEqual(stack, template);
        }
        grid.setInventorySlotContents(cell, copyOne(stack));
        ItemStack result = recipe.matches(grid, world) ? recipe.getCraftingResult(grid) : null;
        return result != null && result.isItemEqual(wanted) && result.stackSize == wanted.stackSize;
    }

    private static boolean canExtract(IInventory inv, int slot, ItemStack stack)
    {
        if (!(inv instanceof ISidedInventory))
        {
            return true;
        }

        for (int side = 0; side < 6; side++)
        {
            if (((ISidedInventory) inv).canExtractItem(slot, stack, side))
            {
                return true;
            }
        }

        return false;
    }

    /** Takes all the ingredients or none of them. */
    private boolean takeAll(List<Ingredient> ingredients, World world, int x, int y, int z)
    {
        for (int i = 0; i < ingredients.size(); i++)
        {
            Ingredient ingredient = ingredients.get(i);
            ItemStack taken = ingredient.inv.decrStackSize(ingredient.slot, 1);
            if (ItemStack.areItemStacksEqual(taken, ingredient.stack))
            {
                ingredient.inv.markDirty();
                continue;
            }

            // the inventory gave something else than it showed
            this.putBack(ingredient, taken, world, x, y, z);
            for (int j = 0; j < i; j++)
            {
                this.putBack(ingredients.get(j), ingredients.get(j).stack.copy(), world, x, y, z);
            }
            return false;
        }

        return true;
    }

    private void putBack(Ingredient from, ItemStack stack, World world, int x, int y, int z)
    {
        if (stack == null || stack.stackSize <= 0)
        {
            return;
        }

        if (from.inv.getStackInSlot(from.slot) == null && from.inv.isItemValidForSlot(from.slot, stack))
        {
            from.inv.setInventorySlotContents(from.slot, stack);
        } else
        {
            RitualAccess.drop(world, x + 0.5, y + 1.5, z + 0.5, SpellHelper.insertStackIntoInventory(stack, from.inv, ForgeDirection.DOWN));
        }
        from.inv.markDirty();
    }

    /** An empty bucket or a worn tool goes back to where the ingredient was. */
    private void returnContainer(Ingredient ingredient, World world, int x, int y, int z)
    {
        Item item = ingredient.stack.getItem();
        if (!item.hasContainerItem(ingredient.stack))
        {
            return;
        }

        ItemStack container = item.getContainerItem(ingredient.stack);
        if (container != null && !(container.isItemStackDamageable() && container.getItemDamage() > container.getMaxDamage()))
        {
            this.putBack(ingredient, container.copy(), world, x, y, z);
        }
    }

    /** The chests of the lower layer, numbered by the direction of the ritual that sends its output there. */
    private Int3 getChestPosition(int side)
    {
        switch (side)
        {
            case 1:
                return new Int3(0, -1, 2);
            case 2:
                return new Int3(-2, -1, 0);
            case 3:
                return new Int3(0, -1, -2);
            default:
                return new Int3(2, -1, 0);
        }
    }

    @Override
    public int getCostPerRefresh()
    {
        return AlchemicalWizardry.ritualCostCrafting[1];
    }

    @Override
    public List<RitualComponent> getRitualComponentList()
    {
        ArrayList<RitualComponent> autoCraftingRitual = new ArrayList();

        this.addCornerRunes(autoCraftingRitual, 1, 1, RitualComponent.EARTH);
        this.addParallelRunes(autoCraftingRitual, 1, 1, RitualComponent.EARTH);
        autoCraftingRitual.add(new RitualComponent(0, 1, 0, RitualComponent.AIR));
        this.addOffsetRunes(autoCraftingRitual, 1, 2, -1, RitualComponent.FIRE);
        this.addCornerRunes(autoCraftingRitual, 1, -1, RitualComponent.FIRE);
        autoCraftingRitual.add(new RitualComponent(-1, -1, 0, RitualComponent.EARTH));
        autoCraftingRitual.add(new RitualComponent(1, -1, 0, RitualComponent.EARTH));
        autoCraftingRitual.add(new RitualComponent(0, -1, -1, RitualComponent.EARTH));
        autoCraftingRitual.add(new RitualComponent(0, -1, 0, RitualComponent.FIRE));
        autoCraftingRitual.add(new RitualComponent(0, -1, 1, RitualComponent.WATER));
        
        return autoCraftingRitual;
    }
    
    public Int3 getSlotPositionForDirection(int slot, int direction)
    {
    	int x = slot % 3 - 1;
    	int z = slot / 3 - 1;
    	switch(direction)
    	{
    	case 1: //NORTH-facing
    		return new Int3(x, 2, z);
    	case 2: //EAST-facing
    		return new Int3(z, 2, -x);
    	case 3: //SOUTH-facing
    		return new Int3(-x, 2, -z);
    	case 4: //WEST-facing
    		return new Int3(-z, 2, x);
    	}
    	return new Int3(0,0,0);
    }
}
