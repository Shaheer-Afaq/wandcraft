package wandcraft.mod_registerers;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import wandcraft.Wandcraft;

public class ModSounds {
    private ModSounds() {
    }


    private static SoundEvent registerSound(String name) {
        Identifier identifier = Wandcraft.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
    }

    public static void initialize() {

    }
}