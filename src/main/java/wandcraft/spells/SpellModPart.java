package wandcraft.spells;

import net.minecraft.world.item.Item;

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
