package WayofTime.alchemicalWizardry.client;

import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.registry.ClientRegistry;

public class KeyBindings 
{
	/** The ability of the worn Omega Armour. */
	public static final KeyBinding OMEGA = new KeyBinding("key.alchemicalwizardry.omega", Keyboard.KEY_O, "key.categories.alchemicalwizardry");
	
	public static void init()
	{
		ClientRegistry.registerKeyBinding(OMEGA);
	}
}
