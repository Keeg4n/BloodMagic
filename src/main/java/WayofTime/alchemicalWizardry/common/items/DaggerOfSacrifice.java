package WayofTime.alchemicalWizardry.common.items;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.entity.IEntityOwnable;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.items.interfaces.IBindable;
import WayofTime.alchemicalWizardry.common.IDemon;
import WayofTime.alchemicalWizardry.common.spell.complex.effect.SpellHelper;
import WayofTime.alchemicalWizardry.api.tile.IBloodAltar;
import WayofTime.alchemicalWizardry.api.protection.ClaimGuard;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A sword only for the enchantments, it is as weak as before and does not wear out. */
public class DaggerOfSacrifice extends ItemSword implements IBindable
{
    /** From Forbidden Magic: more experience from what was killed. */
    private static final String EDUCATIONAL = "enchantment.educational";

    public DaggerOfSacrifice()
    {
        super(AlchemicalWizardry.bloodBoundToolMaterial);
        this.maxStackSize = 1;
        setCreativeTab(AlchemicalWizardry.tabBloodMagic);
        setFull3D();
        setMaxDamage(100);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister)
    {
        this.itemIcon = iconRegister.registerIcon("AlchemicalWizardry:DaggerOfSacrifice");
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase victim, EntityLivingBase attacker)
    {
        if (victim == null || attacker == null || attacker.worldObj.isRemote || !SacrificeValue.canBeSacrificed(victim))
        {
            return false;
        }

        EntityPlayer player = attacker instanceof EntityPlayer ? (EntityPlayer) attacker : null;
        if (player != null && !mayKill(player, victim))
        {
            return false;
        }

        World world = victim.worldObj;

        if (victim instanceof IDemon)
        {
            ((IDemon) victim).setDropCrystal(false);
            this.findAndNotifyAltarOfDemon(world, victim);
        }

        if (findAndFillAltar(world, victim, SacrificeValue.of(victim)))
        {
            for (int i = 0; i < 8; i++)
            {
                SpellHelper.sendIndexedParticleToAllAround(world, victim.posX, victim.posY, victim.posZ, 20, world.provider.dimensionId, 1, victim.posX, victim.posY, victim.posZ);
            }

            victim.setHealth(-1);
            //The enchantments look for the killer and for what is in his hand
            victim.onDeath(player == null ? DamageSource.generic : DamageSource.causePlayerDamage(player));
        }

        return false;
    }

    /** The hit of a machine was already allowed by the claim, a second question on behalf of nobody would only be refused. */
    private static boolean mayKill(EntityPlayer player, EntityLivingBase victim)
    {
        boolean machine = SpellHelper.isFakePlayer(player);
        if (machine && !AlchemicalWizardry.machinesMaySacrifice)
        {
            return false;
        }

        //The owner of a pet may be offline, only the saved id is known then
        IEntityOwnable pet = victim instanceof IEntityOwnable ? (IEntityOwnable) victim : null;
        boolean foreignPet = pet != null && pet.func_152113_b() != null && !pet.func_152113_b().isEmpty() && pet.getOwner() != player;
        return !foreignPet && (machine || ClaimGuard.canHarm(player, victim));
    }

    /** Golems can only click on blocks, so they hit a creature that stands at the clicked one. */
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
    {
        if (world.isRemote || !AlchemicalWizardry.machinesMaySacrifice || !SpellHelper.isFakePlayer(player))
        {
            return false;
        }

        List victims = world.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1).expand(1, 1, 1));
        for (Object found : victims)
        {
            EntityLivingBase victim = (EntityLivingBase) found;
            if (SacrificeValue.canBeSacrificed(victim) && this.getAltar(victim) != null)
            {
                player.attackTargetEntityWithCurrentItem(victim);
                break;
            }
        }
        //Otherwise the game goes on with a use in the air, which fails on Thermos for a player without a connection
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
    {
        return stack;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack)
    {
        return EnumAction.none;
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase miner)
    {
        return false;
    }

    /** Not at the table: a stronger blow would kill before the sacrifice. */
    @Override
    public int getItemEnchantability()
    {
        return 0;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book)
    {
        for (Object id : EnchantmentHelper.getEnchantments(book).keySet())
        {
            Enchantment enchantment = Enchantment.enchantmentsList[(Integer) id];
            if (enchantment != Enchantment.looting && !EDUCATIONAL.equals(enchantment.getName()))
            {
                return false;
            }
        }
        return true;
    }

    public float func_82803_g()
    {
        return 4.0F;
    }

    @Override
    public void addInformation(ItemStack par1ItemStack, EntityPlayer par2EntityPlayer, List par3List, boolean par4)
    {
        par3List.add(StatCollector.translateToLocal("tooltip.caution.desc1"));
        par3List.add(StatCollector.translateToLocal("tooltip.caution.desc2"));
        par3List.add(StatCollector.translateToLocal("tooltip.daggerofsacrifice.enchant"));
        par3List.add(StatCollector.translateToLocal("tooltip.daggerofsacrifice.machine"));
    }

    @Override
    public float func_150893_a(ItemStack par1ItemStack, Block par2Block)
    {
        if (par2Block == Blocks.web)
        {
            return 15.0F;
        } else
        {
            Material material = par2Block.getMaterial();
            return material != Material.plants && material != Material.vine && material != Material.coral && material != Material.leaves && material != Material.gourd ? 1.0F : 1.5F;
        }
    }

    @Override
    public boolean getIsRepairable(ItemStack par1ItemStack, ItemStack par2ItemStack)
    {
        return false;
    }

    @Override
    public Multimap getItemAttributeModifiers()
    {
        Multimap multimap = HashMultimap.create();
        multimap.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Tool modifier", 1.0d, 0));
        return multimap;
    }

    public boolean findAndNotifyAltarOfDemon(World world, EntityLivingBase sacrifice)
    {
        IBloodAltar altarEntity = this.getAltar(sacrifice);

        if (altarEntity == null)
        {
            return false;
        }

        altarEntity.addToDemonBloodDuration(50);
        
        return true;
    }
    
    public boolean findAndFillAltar(World world, EntityLivingBase sacrifice, int amount)
    {
        IBloodAltar altarEntity = this.getAltar(sacrifice);

        if (altarEntity == null)
        {
            return false;
        }

        altarEntity.sacrificialDaggerCall(amount, true);
        altarEntity.startCycle();
        return true;
    }

    private IBloodAltar getAltar(EntityLivingBase sacrifice)
    {
        return this.getAltar(sacrifice.worldObj, (int) Math.round(sacrifice.posX - 0.5f), (int) sacrifice.posY, (int) Math.round(sacrifice.posZ - 0.5f));
    }

    public IBloodAltar getAltar(World world, int x, int y, int z)
    {
        TileEntity tileEntity;

        for (int i = -2; i <= 2; i++)
        {
            for (int j = -2; j <= 2; j++)
            {
                for (int k = -2; k <= 1; k++)
                {
                    tileEntity = world.getTileEntity(i + x, k + y, j + z);

                    if ((tileEntity instanceof IBloodAltar))
                    {
                        return (IBloodAltar) tileEntity;
                    }
                }
            }
        }

        return null;
    }
}
