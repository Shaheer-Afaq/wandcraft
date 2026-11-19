package wandcraft.items;

import net.minecraft.world.item.Item;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;

public class SpellModPart extends Item {

    private final SpellMod mod;

    public SpellModPart(Properties properties, SpellMod mod) {
        super(properties);
        this.mod = mod;
    }

    public SpellMod getMod() {
        return mod;
    }
}
