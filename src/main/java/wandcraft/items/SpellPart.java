package wandcraft.items;

import net.minecraft.world.item.Item;
import wandcraft.spells.Spell;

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
