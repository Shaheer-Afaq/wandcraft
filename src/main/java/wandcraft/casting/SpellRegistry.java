package wandcraft.casting;

import wandcraft.casting.spells.FireSpells;
import wandcraft.casting.spells.LevitationSpells;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

import java.util.HashMap;

public class SpellRegistry {
    private static final HashMap<SpellKey, SpellHandler> HANDLERS = new HashMap<>();

    public static void register(Spell spell, SpellType type, SpellHandler handler) {
        HANDLERS.put(new SpellKey(spell, type), handler);
    }

    public static void initialize(){
        FireSpells.register();
        LevitationSpells.register();
    }

    public static SpellHandler get(Spell spell, SpellType type) {
        return HANDLERS.get(new SpellKey(spell, type));
    }
}

