package wandcraft.casting;

import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

public record SpellKey(Spell spell, SpellType type) {}
