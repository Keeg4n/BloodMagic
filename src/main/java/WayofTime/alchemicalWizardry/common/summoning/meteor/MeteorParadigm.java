package WayofTime.alchemicalWizardry.common.summoning.meteor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;

public class MeteorParadigm
{
    public List<MeteorParadigmComponent> componentList = new ArrayList();
    public ItemStack focusStack;
    public int radius;
    /** LP for the fall, besides the activation of the ritual. */
    public int cost;
    /** What lies in the middle, seven blocks. Empty - the same as around it. */
    public String coreBlock = "";
    public static int maxChance = 1000;

    public static Random rand = new Random();

    public MeteorParadigm(ItemStack focusStack, int radius)
    {
        this.focusStack = focusStack;
        this.radius = radius;
    }

    public void parseStringArray(String[] oreArray)
    {
        for (int i = 0; i + 1 < oreArray.length; i += 2)
        {
            String oreName = oreArray[i];
            int oreChance = Integer.parseInt(oreArray[i + 1]);
            MeteorParadigmComponent mpc = new MeteorParadigmComponent(oreName, oreChance);
            componentList.add(mpc);
        }
    }

    private static void placeBlock(ItemStack blockStack, EntityPlayer owner, World world, int x, int y, int z)
    {
        ((ItemBlock) blockStack.getItem()).placeBlockAt(blockStack.copy(), owner, world, x, y, z, 0, 0, 0, 0, blockStack.getItemDamage());
        world.markBlockForUpdate(x, y, z);
    }

    public void createMeteorImpact(World world, int x, int y, int z, boolean[] flags, Entity meteor, EntityPlayer owner)
    {
        boolean hasTerrae = false;
        boolean hasOrbisTerrae = false;
        boolean hasCrystallos = false;
        boolean hasIncendium = false;
        boolean hasTennebrae = false;

        if (flags != null && flags.length >= 5)
        {
            hasTerrae = flags[0];
            hasOrbisTerrae = flags[1];
            hasCrystallos = flags[2];
            hasIncendium = flags[3];
            hasTennebrae = flags[4];
        }

        int newRadius = radius;
        int chance = maxChance;

        if (hasOrbisTerrae)
        {
            newRadius += 2;
            chance += 200;
        } else if (hasTerrae)
        {
            newRadius += 1;
            chance += 100;
        }

        ItemStack core = this.coreBlock.isEmpty() ? null : MeteorNames.findBlock(this.coreBlock);

        new MeteorExplosion(world, meteor, owner, x, y, z, newRadius * 4, AlchemicalWizardry.doMeteorsDestroyBlocks).explode();

        float iceChance = hasCrystallos ? 1 : 0;
        float soulChance = hasIncendium ? 1 : 0;
        float obsidChance = hasTennebrae ? 1 : 0;

        float totalChance = iceChance + soulChance + obsidChance;

        for (int i = -newRadius; i <= newRadius; i++)
        {
            for (int j = -newRadius; j <= newRadius; j++)
            {
                for (int k = -newRadius; k <= newRadius; k++)
                {
                    if (i * i + j * j + k * k >= (newRadius + 0.50f) * (newRadius + 0.50f))
                    {
                        continue;
                    }

                    if (!world.isAirBlock(x + i, y + j, z + k) || !ClaimGuard.canPlace(owner, world, x + i, y + j, z + k))
                    {
                        continue;
                    }

                    if (core != null && i * i + j * j + k * k <= 1)
                    {
                        placeBlock(core, owner, world, x + i, y + j, z + k);
                        continue;
                    }

                    int randNum = world.rand.nextInt(chance);
                    boolean hasPlacedBlock = false;

                    for (MeteorParadigmComponent mpc : componentList)
                    {
                        if (mpc == null || !mpc.isValidBlockParadigm())
                        {
                            continue;
                        }

                        randNum -= mpc.getChance();

                        if (randNum < 0)
                        {
                            ItemStack blockStack = mpc.getValidBlockParadigm();
                            if(blockStack != null && blockStack.getItem() instanceof ItemBlock)
                            {
                                placeBlock(blockStack, owner, world, x + i, y + j, z + k);
                                hasPlacedBlock = true;
                                break;
                            }
//                            world.setBlock(x + i, y + j, z + k, Block.getBlockById(Item.getIdFromItem(blockStack.getItem())), blockStack.getItemDamage(), 3);
//                            hasPlacedBlock = true;
//                            break;
                        }
                    }

                    if (!hasPlacedBlock)
                    {
                        float randChance = rand.nextFloat() * totalChance;

                        if (randChance < iceChance)
                        {
                            world.setBlock(x + i, y + j, z + k, Blocks.ice, 0, 3);
                        } else
                        {
                            randChance -= iceChance;

                            if (randChance < soulChance)
                            {
                                switch (rand.nextInt(3))
                                {
                                    case 0:
                                        world.setBlock(x + i, y + j, z + k, Blocks.soul_sand, 0, 3);
                                        break;
                                    case 1:
                                        world.setBlock(x + i, y + j, z + k, Blocks.glowstone, 0, 3);
                                        break;
                                    case 2:
                                        world.setBlock(x + i, y + j, z + k, Blocks.netherrack, 0, 3);
                                        break;
                                }
                            } else
                            {
                                randChance -= soulChance;

                                if (randChance < obsidChance)
                                {
                                    world.setBlock(x + i, y + j, z + k, Blocks.obsidian, 0, 3);
                                } else
                                {
                                    randChance -= obsidChance;

                                    world.setBlock(x + i, y + j, z + k, Blocks.stone, 0, 3);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
