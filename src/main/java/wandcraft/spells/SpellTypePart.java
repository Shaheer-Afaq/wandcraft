package wandcraft.spells;

import net.minecraft.world.item.Item;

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
