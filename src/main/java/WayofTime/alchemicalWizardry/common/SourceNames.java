package WayofTime.alchemicalWizardry.common;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;
import WayofTime.alchemicalWizardry.api.rituals.Rituals;

/** Names for the chat in the language of the reader. Rituals of other mods have only the name they were registered with. */
public final class SourceNames
{
    private SourceNames()
    {
    }

    public static IChatComponent ritual(String id)
    {
        String key = Rituals.getTranslationKey(id);
        return StatCollector.canTranslate(key) ? new ChatComponentTranslation(key) : new ChatComponentText(Rituals.getNameOfRitual(id));
    }

    /** The name of a source of the network journal. */
    public static IChatComponent source(String source)
    {
        for (String id : Rituals.ritualMap.keySet())
        {
            if (Rituals.getTranslationKey(id).equals(source))
            {
                return ritual(id);
            }
        }
        return new ChatComponentTranslation(source);
    }
}
