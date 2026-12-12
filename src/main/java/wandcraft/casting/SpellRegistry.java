package wandcraft.casting;

import wandcraft.casting.spells.EmberSpells;
import wandcraft.casting.spells.LevitationSpells;
import wandcraft.casting.spells.RewindSpells;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

import java.util.HashMap;

public class SpellRegistry {

    public record SpellKey(Spell spell, SpellType type) {}

    @FunctionalInterface
    public interface SpellHandler {
        boolean cast(CastContext ctx);
    }

    private static final HashMap<SpellKey, SpellHandler> HANDLERS = new HashMap<>();

    public static void register(Spell spell, SpellType type, SpellHandler handler) {
        HANDLERS.put(new SpellKey(spell, type), handler);
    }

    public static void initialize(){
        EmberSpells.register();
        LevitationSpells.register();
        RewindSpells.register();
    }

    public static SpellHandler get(Spell spell, SpellType type) {
        return HANDLERS.get(new SpellKey(spell, type));
    }
}

