package wandcraft.casting.spells;

import wandcraft.casting.CastContext;
import wandcraft.casting.SpellRegistry;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

public class ElectroSpells {

    public static void register(){
        SpellRegistry.register(Spell.ELECTRO, SpellType.MELEE, ElectroSpells::melee);
        SpellRegistry.register(Spell.ELECTRO, SpellType.RANGE, ElectroSpells::range);
        SpellRegistry.register(Spell.ELECTRO, SpellType.SELF, ElectroSpells::self);
    }

    private static boolean melee(CastContext ctx){
        return true;
    }
    private static boolean range(CastContext ctx){
        return true;
    }
    private static boolean self(CastContext ctx){
        return true;
    }
}
