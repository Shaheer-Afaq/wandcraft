package wandcraft.wand;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;
import wandcraft.spells.SpellType;

public record StoredSpell(Spell spell, SpellType type, SpellMod mod) {
    public static final Codec<StoredSpell> CODEC = RecordCodecBuilder.create(builder ->
        builder.group(
            Spell.CODEC.fieldOf("spell").forGetter(StoredSpell::spell),
            SpellType.CODEC.fieldOf("type").forGetter(StoredSpell::type),
            SpellMod.CODEC.fieldOf("mod").forGetter(StoredSpell::mod)
        ).apply(builder, StoredSpell::new)
    );

    public float cost(){
        return spell().cost() + type.cost() + mod().cost();
    }
}

