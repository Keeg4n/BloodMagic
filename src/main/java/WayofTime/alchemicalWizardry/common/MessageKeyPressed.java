package WayofTime.alchemicalWizardry.common;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import WayofTime.alchemicalWizardry.common.items.armour.OmegaArmour;
import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.spell.APISpellHelper;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

public class MessageKeyPressed implements IMessage, IMessageHandler<MessageKeyPressed, IMessage>
{
    private byte keyPressed;

    public MessageKeyPressed()
    {
    }

    public MessageKeyPressed(Key key)
    {
        if (key == Key.OMEGA_ACTIVE)
        {
            this.keyPressed = (byte) Key.OMEGA_ACTIVE.ordinal();
        }
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.keyPressed = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeByte(keyPressed);
    }

    @Override
    public IMessage onMessage(MessageKeyPressed message, MessageContext ctx)
    {
        EntityPlayer entityPlayer = ctx.getServerHandler().playerEntity;

        if(message.keyPressed == Key.OMEGA_ACTIVE.ordinal())
        {
        	if(entityPlayer != null)
            {
            	ItemStack[] armourInventory = entityPlayer.inventory.armorInventory;
            	if(armourInventory[2] != null)
            	{
            		ItemStack chestStack = armourInventory[2];
            		if(chestStack.getItem() instanceof OmegaArmour)
            		{
            			useOmegaKey(entityPlayer, chestStack);
            		}
            	}
            }
        }

        return null;
    }
    
    /** The client can send this as often as it wants, so everything is checked here. */
    private void useOmegaKey(EntityPlayer player, ItemStack chestStack)
    {
        OmegaArmour armour = (OmegaArmour) chestStack.getItem();

        if (player.getHealth() <= 0 || armour.paradigm == null || !armour.paradigm.isPlayerWearingFullSet(player) || APISpellHelper.getPlayerCurrentReagentAmount(player) <= 0)
        {
            return;
        }

        long now = player.worldObj.getTotalWorldTime();
        long last = player.getEntityData().getLong("BM:OmegaKeyUsed");
        if (last > 0 && now >= last && now - last < AlchemicalWizardry.omegaKeyCooldown)
        {
            return;
        }

        player.getEntityData().setLong("BM:OmegaKeyUsed", now);
        armour.onOmegaKeyPressed(player, chestStack);
    }

    public enum Key
    {
    	OMEGA_ACTIVE
    }
}
