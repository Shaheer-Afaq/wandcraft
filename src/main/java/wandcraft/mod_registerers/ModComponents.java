package wandcraft.mod_registerers;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import wandcraft.Wandcraft;
import wandcraft.wand.WandSpells;

public class ModComponents {

    public static final DataComponentType<WandSpells> WAND_SPELLS = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Wandcraft.id("wand_spells"),
            DataComponentType.<WandSpells>builder().persistent(WandSpells.CODEC).build()
    );
    public static void initialize() {

    }
}