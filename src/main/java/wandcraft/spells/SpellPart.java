package wandcraft.spells;

import net.minecraft.world.item.Item;

public class SpellPart extends Item {

    private final Spell spell;

    public SpellPart(Properties properties, Spell spell) {
        super(properties);
        this.spell = spell;
    }

    public Spell getSpell() {
        return spell;
    }
}
