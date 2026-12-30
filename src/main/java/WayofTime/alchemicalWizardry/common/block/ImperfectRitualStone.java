package WayofTime.alchemicalWizardry.common.block;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.ModBlocks;
import WayofTime.alchemicalWizardry.api.soulNetwork.NetworkJournal;
import WayofTime.alchemicalWizardry.api.soulNetwork.SoulNetworkHandler;
import WayofTime.alchemicalWizardry.api.protection.HarmlessEffects;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public class ImperfectRitualStone extends Block
{
    public static int cooldownSeconds = 10;
    private static final Map<String, Long> lastUse = new HashMap<String, Long>();

    public ImperfectRitualStone()
    {
        super(Material.iron);
        setHardness(2.0F);
        setResistance(5.0F);
        setCreativeTab(AlchemicalWizardry.tabBloodMagic);
        this.setBlockName("imperfectRitualStone");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister)
    {
        this.blockIcon = iconRegister.registerIcon("AlchemicalWizardry:ImperfectRitualStone");
    }

    /** These rituals change the weather and the time for the whole world: only for LP the player really has, and not without a pause. */
    private boolean pay(World world, EntityPlayer player, int cost)
    {
        if (world.isRemote || player.capabilities.isCreativeMode)
        {
            return true;
        }

        String name = SpellHelper.getUsername(player);
        Long last = lastUse.get(name);
        long now = System.currentTimeMillis();

        if (last != null && now - last < cooldownSeconds * 1000L || !SoulNetworkHandler.canSyphonFromOnlyNetwork(name, cost))
        {
            world.playSoundAtEntity(player, "random.fizz", 0.5F, 1.0F);
            return false;
        }

        boolean begun = NetworkJournal.begin(ModBlocks.imperfectRitualStone.getUnlocalizedName() + ".name");
        SoulNetworkHandler.syphonFromNetwork(name, cost);
        NetworkJournal.end(begun);
        lastUse.put(name, now);
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float xOff, float yOff, float zOff)
    {
    	if(SpellHelper.isFakePlayer(player))
    	{
    		return false;
    	}
        {
            Block block = world.getBlock(x, y + 1, z);

            if (block == Blocks.water && !AlchemicalWizardry.ritualWeakDisabledThunderstorm)
            {
                // the client learns about the weather from the server
                if (world.isRemote || !this.pay(world, player, AlchemicalWizardry.ritualWeakCostThunderstorm))
                {
                    return true;
                }

                HarmlessEffects.lightning(world, x, y + 2, z);
                world.getWorldInfo().setRaining(true);
                world.getWorldInfo().setThunderTime(0);
                world.getWorldInfo().setThundering(true);
                return true;
            } else if (block == Blocks.coal_block && !AlchemicalWizardry.ritualWeakDisabledZombie) {
                if (!this.pay(world, player, AlchemicalWizardry.ritualWeakCostZombie))
                {
                    return true;
                }

                EntityZombie zomb = new EntityZombie(world);
                zomb.setPosition(x + 0.5, y + 2, z + 0.5);
                zomb.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 2000));
                zomb.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 20000, 7));
                zomb.addPotionEffect(new PotionEffect(Potion.resistance.id, 20000, 3));

                if (!world.isRemote)
                {
                    world.spawnEntityInWorld(zomb);
                    HarmlessEffects.lightning(world, x, y + 2, z);
                }

                return true;
            } else if (block == Blocks.lapis_block && !AlchemicalWizardry.ritualWeakDisabledNight)
            {
                if (!this.pay(world, player, AlchemicalWizardry.ritualWeakCostNight))
                {
                    return true;
                }

                if (!world.isRemote)
                {
                    HarmlessEffects.lightning(world, x, y + 2, z);
                    world.setWorldTime((world.getWorldTime() / 24000) * 24000 + 13800);
                }
            } else if (block == Blocks.bedrock && !AlchemicalWizardry.ritualWeakDisabledResistance)
            {
                if (!this.pay(world, player, AlchemicalWizardry.ritualWeakCostResistance))
                {
                    return true;
                }

                if (!world.isRemote)
                {
                    HarmlessEffects.lightning(world, x, y + 2, z);
                    player.addPotionEffect(new PotionEffect(Potion.resistance.id, 60 * 20, 1));
                }
            }
        }
        return false;
    }
}
