package wandcraft.casting;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;
import wandcraft.spells.SpellType;

public class CastContext {
    public final ServerLevel level;
    public final ServerPlayer caster;
    public final Spell spell;
    public final SpellType spellType;
    public final boolean isStrong;
    public final boolean isLong;
    public final boolean isSplash;
    public int age = 0;
    public int totalTicks = 0;

    public CastContext(ServerPlayer caster, Spell spell, SpellType spellType, SpellMod mod) {
        this.level = caster.level();
        this.caster = caster;
        this.spell = spell;
        this.spellType = spellType;
        this.isStrong = mod == SpellMod.STRONG;
        this.isLong = mod == SpellMod.LONG;
        this.isSplash = mod == SpellMod.SPLASH;
    }

    public float progress(){
        return totalTicks == 0? 1f: Math.min(1f, (float) age /totalTicks);
    }

    public int ticksLeft(){return totalTicks - age;}
}
