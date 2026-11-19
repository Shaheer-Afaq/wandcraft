package wandcraft.items;

import net.minecraft.world.item.Item;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

public class SpellTypePart extends Item {

    private final SpellType type;

    public SpellTypePart(Properties properties, SpellType type) {
        super(properties);
        this.type = type;
    }

    public SpellType getType() {
        return type;
    }
}
